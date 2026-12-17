package com.example.payroll.employee;

import com.example.payroll.common.ResourceNotFoundException;
import com.example.payroll.security.AccessRules;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * API REST de funcionários: GET, POST, PUT e DELETE em /employees.
 */
@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private static final String RESOURCE_NAME = "Funcionário";

    private final EmployeeRepository employeeRepository;
    private final EmployeeModelAssembler employeeAssembler;

    public EmployeeController(EmployeeRepository employeeRepository, EmployeeModelAssembler employeeAssembler) {
        this.employeeRepository = employeeRepository;
        this.employeeAssembler = employeeAssembler;
    }

    @GetMapping
    public CollectionModel<EntityModel<Employee>> findAll() {
        List<EntityModel<Employee>> employees = employeeRepository.findAll().stream()
                .map(employeeAssembler::toModel)
                .toList();

        return CollectionModel.of(employees,
                linkTo(methodOn(EmployeeController.class).findAll()).withSelfRel());
    }

    @GetMapping("/{id}")
    public EntityModel<Employee> findOne(@PathVariable Long id) {
        Employee employee = findEmployeeOrThrow(id);
        return employeeAssembler.toModel(employee);
    }

    @PreAuthorize(AccessRules.USER_OR_ADMIN)
    @PostMapping
    public ResponseEntity<EntityModel<Employee>> create(@RequestBody Employee newEmployee) {
        EntityModel<Employee> savedEmployee = employeeAssembler.toModel(employeeRepository.save(newEmployee));

        return ResponseEntity
                .created(savedEmployee.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(savedEmployee);
    }

    @PreAuthorize(AccessRules.USER_OR_ADMIN)
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Employee>> replace(@RequestBody Employee newEmployee, @PathVariable Long id) {
        Employee updatedEmployee = employeeRepository.findById(id)
                .map(employee -> {
                    employee.setName(newEmployee.getName());
                    employee.setRole(newEmployee.getRole());
                    return employeeRepository.save(employee);
                })
                .orElseGet(() -> employeeRepository.save(newEmployee));

        EntityModel<Employee> employeeModel = employeeAssembler.toModel(updatedEmployee);
        return ResponseEntity
                .created(employeeModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(employeeModel);
    }

    @PreAuthorize(AccessRules.ADMIN_ONLY)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        findEmployeeOrThrow(id);
        employeeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }
}
