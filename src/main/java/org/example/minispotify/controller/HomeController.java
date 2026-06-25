package org.example.minispotify.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index(HttpServletRequest request) {
        return resolveHomeRedirect();
    }

    /**
     * Endpoint "puente" usado como defaultSuccessUrl por Spring Security.
     * Decide segun el rol del usuario autenticado y redirige a su dashboard.
     * Esto evita el loop infinito entre "/" y "/login".
     */
    @GetMapping("/postLogin")
    public String postLogin() {
        return resolveHomeRedirect();
    }

    private String resolveHomeRedirect() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Si hay sesion activa, redirigir segun rol (NO a /login)
        if (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal())) {

            for (GrantedAuthority authority : auth.getAuthorities()) {
                if ("ROLE_ADMIN".equals(authority.getAuthority())) {
                    return "redirect:/admin";
                }
            }
            return "redirect:/user";
        }

        // Sin sesion → al login
        return "redirect:/login";
    }
}