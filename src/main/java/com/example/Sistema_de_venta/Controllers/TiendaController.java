package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping
public class TiendaController {

    @Autowired
    private ProductoService productoService;

    @GetMapping("/")
    public String paginaInicio(Model model) {
        List<Producto> productos = productoService.obtenerTodos();
        
        model.addAttribute("productos", productos);
        model.addAttribute("titulo", "BIENVENIDO A C&M ESTILOS");
        model.addAttribute("categorias", productoService.obtenerCategorias());
        
        return "tienda/catalogo";
    }

    @GetMapping("/tienda")
    public String mostrarTienda(@RequestParam(value = "categoria", required = false) String categoria,
                                @RequestParam(value = "ofertas", required = false) Boolean ofertas,
                                Model model) {
        
        List<Producto> productos;
        String titulo;
        
        if (categoria != null && !categoria.trim().isEmpty()) {
            productos = productoService.obtenerTodos().stream()
                    .filter(p -> categoria.equalsIgnoreCase(p.getCategoria()) || 
                               p.getCategoria().toLowerCase().contains(categoria.toLowerCase()))
                    .toList();
            titulo = categoria.toUpperCase();
        } else if (ofertas != null && ofertas) {
            productos = productoService.obtenerTodos().stream()
                    .filter(p -> p.getDescuento() > 0)
                    .toList();
            titulo = "OFERTAS ESPECIALES";
        } else {
            productos = productoService.obtenerTodos();
            titulo = "PRODUCTOS DISPONIBLES";
        }
        
        model.addAttribute("productos", productos);
        model.addAttribute("titulo", titulo);
        
        return "tienda/catalogo";
    }

    @GetMapping("/nosotros")
    public String paginaNosotros(Model model) {
        return "tienda/nosotros";
    }

    @GetMapping("/contacto")
    public String paginaContacto(Model model) {
        return "tienda/contacto";
    }
}
