package com.example.payroll.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET /me devolve quem está autenticado. O cliente Android usa-o para validar o login.
 */
@RestController
public class AccountController {

    public record AccountInfo(String username, List<String> roles) {
    }

    @GetMapping("/me")
    public AccountInfo currentAccount(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.replace("ROLE_", ""))
                .sorted()
                .toList();

        return new AccountInfo(authentication.getName(), roles);
    }
}
