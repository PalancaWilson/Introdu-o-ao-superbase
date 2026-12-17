package com.example.payroll.common;

/**
 * Lançada quando um recurso (funcionário, encomenda...) não existe na base de dados.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " " + id + " não encontrado(a)");
    }
}
