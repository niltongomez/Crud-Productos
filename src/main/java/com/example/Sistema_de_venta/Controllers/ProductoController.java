package com.example.Sistema_de_venta.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @GetMapping({"", "/"})
    public String redirigirATienda() {
        return "redirect:/tienda";
    }
}
