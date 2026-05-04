package com.example.Sistema_de_venta.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controlador de autenticación
 * Maneja las rutas relacionadas con login y logout
 */
@Controller
public class AuthController {

    @GetMapping("/admin-login")
    public String adminLogin(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        return "redirect:/login?admin=true";
    }

    /**
     * Muestra la página de login
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Página de acceso denegado
     */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "error/403"; 
    }
}
