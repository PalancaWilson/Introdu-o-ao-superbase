package com.example.payroll.security;

/**
 * Expressões de segurança (Spring EL) usadas nas anotações @PreAuthorize.
 * Ficam aqui num só sítio para ser fácil ver quem pode fazer o quê.
 */
public final class AccessRules {

    /** Qualquer utilizador com sessão iniciada (USER ou ADMIN). */
    public static final String USER_OR_ADMIN = "hasAnyRole('USER', 'ADMIN')";

    /** Só administradores. */
    public static final String ADMIN_ONLY = "hasRole('ADMIN')";

    private AccessRules() {
        // Classe só com constantes.
    }
}
