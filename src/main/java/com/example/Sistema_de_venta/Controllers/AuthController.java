package com.example.Sistema_de_venta.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador mínimo para rutas heredadas de autenticación.
 * El sistema está en modo público (sin seguridad) por petición del cliente.
 */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginRedirect() {
        return "redirect:/tienda";
    }

    @GetMapping("/error/403")
    public String error403() {
        return "error/403"; 
    }

    @GetMapping("/login/success")
    public String loginSuccess() {
        return "redirect:/tienda";
    }
}
