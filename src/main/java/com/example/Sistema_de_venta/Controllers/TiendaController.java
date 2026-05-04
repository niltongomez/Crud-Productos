package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping
public class TiendaController {

    private final ProductoService productoService;

    public TiendaController(ProductoService productoService) {
        this.productoService = productoService;
    }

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

    @GetMapping("/producto/{id}")
    public String detalleProducto(@PathVariable Long id, Model model) {
        try {
            Producto producto = productoService.obtenerPorId(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
            
            // Obtener productos relacionados de la misma categoría
            List<Producto> relacionados = productoService.obtenerTodos().stream()
                    .filter(p -> p.getCategoria().equalsIgnoreCase(producto.getCategoria()) 
                            && !p.getId().equals(id)
                            && p.getStockDisponible() > 0)
                    .limit(4)
                    .toList();
            
            model.addAttribute("producto", producto);
            model.addAttribute("relacionados", relacionados);
            
            return "tienda/detalle-producto";
        } catch (Exception e) {
            return "redirect:/tienda";
        }
    }
}
