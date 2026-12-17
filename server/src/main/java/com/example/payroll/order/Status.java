package com.example.payroll.order;

/**
 * Estados possíveis de uma encomenda.
 * Uma encomenda nasce IN_PROGRESS e só daí pode passar a COMPLETED ou CANCELLED.
 */
public enum Status {
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
