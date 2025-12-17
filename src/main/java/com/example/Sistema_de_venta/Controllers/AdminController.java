package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Service.FileStorageService;
import com.example.Sistema_de_venta.Service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Controlador para el panel de administración.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductoService productoService;
    private final FileStorageService fileStorageService;

    @Autowired
    public AdminController(ProductoService productoService, FileStorageService fileStorageService) {
        this.productoService = productoService;
        this.fileStorageService = fileStorageService;
    }

    // ===============================================================
    // Mostrar panel de administración de productos
    // ===============================================================
    @GetMapping
    public String visualizarAdminProductos(Model model) {
        model.addAttribute("productos", productoService.obtenerTodos());
        return "admin/productos"; // → src/main/resources/templates/admin/productos.html
    }

    // ===============================================================
    // Mostrar formulario para registrar producto nuevo
    // ===============================================================
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevoProducto(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("accion", "crear");
        return "form_producto";
    }

    // ===============================================================
    // Registrar nuevo producto
    // ===============================================================
    @PostMapping("/guardar")
    public String registrarProducto(@ModelAttribute("producto") Producto producto,
                                   @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile) {
        try {
            // Guardar imagen si se subió una
            if (imagenFile != null && !imagenFile.isEmpty()) {
                String nombreImagen = fileStorageService.guardarImagen(imagenFile);
                producto.setImagen(nombreImagen);
            }
            productoService.guardar(producto);
        } catch (IOException e) {
            // Manejar error de subida de archivo
            return "redirect:/admin?error=imagen";
        }
        return "redirect:/admin";
    }

    // ===============================================================
    // Mostrar formulario de edición
    // ===============================================================
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Producto producto = productoService.obtenerPorId(id).orElse(null);
        if (producto == null) {
            return "redirect:/admin";
        }
        model.addAttribute("producto", producto);
        model.addAttribute("accion", "editar");
        return "form_producto";
    }

    // ===============================================================
    // Procesar modificación
    // ===============================================================
    @PostMapping("/actualizar/{id}")
    public String modificarProducto(@PathVariable Long id,
                                   @ModelAttribute Producto producto,
                                   @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile) {
        try {
            // Si se subió una nueva imagen
            if (imagenFile != null && !imagenFile.isEmpty()) {
                // Eliminar imagen anterior si existe
                Producto productoExistente = productoService.obtenerPorId(id).orElse(null);
                if (productoExistente != null && productoExistente.getImagen() != null) {
                    fileStorageService.eliminarImagen(productoExistente.getImagen());
                }
                // Guardar nueva imagen
                String nombreImagen = fileStorageService.guardarImagen(imagenFile);
                producto.setImagen(nombreImagen);
            }
            productoService.actualizar(id, producto);
        } catch (IOException e) {
            return "redirect:/admin?error=imagen";
        }
        return "redirect:/admin";
    }

    // ===============================================================
    // Eliminar producto
    // ===============================================================
    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id) {
        // Obtener producto para conocer la imagen (no eliminar todavía)
        Producto producto = productoService.obtenerPorId(id).orElse(null);
        if (producto == null) {
            return "redirect:/admin";
        }
        try {
            // Intentar eliminar el producto. Si hay ventas que lo referencian,
            // se lanzará DataIntegrityViolationException y no eliminaremos la imagen.
            productoService.eliminar(id);
            // Solo eliminar la imagen si la eliminación del producto fue exitosa
            if (producto.getImagen() != null) {
                fileStorageService.eliminarImagen(producto.getImagen());
            }
            return "redirect:/admin?success=eliminado";
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            // Producto referenciado por ventas, no se puede eliminar
            return "redirect:/admin?error=constraint";
        } catch (Exception ex) {
            return "redirect:/admin?error=unknown";
        }
    }

   
    @PostMapping("/stock/{id}")
    public String actualizarStock(@PathVariable Long id,
                                  @RequestParam("cantidadCambio") int cantidadCambio) {
        productoService.actualizarStock(id, cantidadCambio);
        return "redirect:/admin";
    }
}