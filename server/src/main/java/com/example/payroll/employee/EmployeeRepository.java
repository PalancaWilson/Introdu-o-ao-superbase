package com.example.payroll.employee;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * O Spring Data cria sozinho os métodos findAll, findById, save, deleteById...
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
