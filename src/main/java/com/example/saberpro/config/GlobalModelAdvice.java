package com.example.saberpro.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("rolActual")
    public String rolActual(Authentication authentication) {
        if (authentication == null) return "INVITADO";
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("INVITADO")
                .replace("ROLE_", "");
    }

    @ModelAttribute("usuarioActual")
    public String usuarioActual(Authentication authentication) {
        return authentication == null ? "" : authentication.getName();
    }
}
