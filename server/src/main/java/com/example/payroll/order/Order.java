package com.example.payroll.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Encomenda guardada na base de dados.
 * A tabela chama-se CUSTOMER_ORDER porque ORDER é uma palavra reservada do SQL.
 */
@Entity
@Table(name = "CUSTOMER_ORDER")
public class Order {

    @Id
    @GeneratedValue
    private Long id;
    private String description;
    private Status status;

    protected Order() {
        // Necessário para o JPA.
    }

    public Order(String description, Status status) {
        this.description = description;
        this.status = status;
    }

    @JsonIgnore
    public boolean isInProgress() {
        return status == Status.IN_PROGRESS;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Order order)) return false;
        return Objects.equals(id, order.id)
                && Objects.equals(description, order.description)
                && status == order.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, description, status);
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", description='" + description + "', status=" + status + "}";
    }
}
