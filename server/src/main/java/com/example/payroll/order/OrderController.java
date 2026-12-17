package com.example.payroll.order;

import com.example.payroll.common.ResourceNotFoundException;
import com.example.payroll.security.AccessRules;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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
 * API REST de encomendas em /orders.
 * Além do CRUD, tem duas ações que mudam o estado: cancelar e concluir.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final String RESOURCE_NAME = "Encomenda";

    private final OrderRepository orderRepository;
    private final OrderModelAssembler orderAssembler;

    public OrderController(OrderRepository orderRepository, OrderModelAssembler orderAssembler) {
        this.orderRepository = orderRepository;
        this.orderAssembler = orderAssembler;
    }

    @GetMapping
    public CollectionModel<EntityModel<Order>> findAll() {
        List<EntityModel<Order>> orders = orderRepository.findAll().stream()
                .map(orderAssembler::toModel)
                .toList();

        return CollectionModel.of(orders,
                linkTo(methodOn(OrderController.class).findAll()).withSelfRel());
    }

    @GetMapping("/{id}")
    public EntityModel<Order> findOne(@PathVariable Long id) {
        return orderAssembler.toModel(findOrderOrThrow(id));
    }

    @PreAuthorize(AccessRules.USER_OR_ADMIN)
    @PostMapping
    public ResponseEntity<EntityModel<Order>> create(@RequestBody Order newOrder) {
        newOrder.setStatus(Status.IN_PROGRESS);
        Order savedOrder = orderRepository.save(newOrder);

        return ResponseEntity
                .created(linkTo(methodOn(OrderController.class).findOne(savedOrder.getId())).toUri())
                .body(orderAssembler.toModel(savedOrder));
    }

    @PreAuthorize(AccessRules.ADMIN_ONLY)
    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        return changeStatus(id, Status.CANCELLED);
    }

    @PreAuthorize(AccessRules.ADMIN_ONLY)
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> complete(@PathVariable Long id) {
        return changeStatus(id, Status.COMPLETED);
    }

    /**
     * Só uma encomenda em curso pode mudar de estado.
     * Caso contrário responde 405 (Method Not Allowed) com a explicação.
     */
    private ResponseEntity<?> changeStatus(Long id, Status newStatus) {
        Order order = findOrderOrThrow(id);

        if (!order.isInProgress()) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.METHOD_NOT_ALLOWED,
                    "Não é possível passar a encomenda para " + newStatus
                            + " porque está no estado " + order.getStatus());
            problem.setTitle("Método não permitido");
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(problem);
        }

        order.setStatus(newStatus);
        return ResponseEntity.ok(orderAssembler.toModel(orderRepository.save(order)));
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }
}
