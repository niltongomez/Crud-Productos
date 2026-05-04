package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Service.FileStorageService;
import com.example.Sistema_de_venta.Service.ProductoService;
import org.springframework.data.domain.Page;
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

    public AdminController(ProductoService productoService, FileStorageService fileStorageService) {
        this.productoService = productoService;
        this.fileStorageService = fileStorageService;
    }

    // ===============================================================
    // Mostrar panel de administración de productos
    // ===============================================================
    @GetMapping
    public String accesoAdmin() {
        return "redirect:/admin-login";
    }

    @GetMapping("/panel")
    public String visualizarAdminProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        int safeSize = Math.min(Math.max(size, 6), 24);
        Page<Producto> productosPage = productoService.obtenerPagina(page, safeSize);

        model.addAttribute("productos", productosPage.getContent());
        model.addAttribute("currentPage", productosPage.getNumber());
        model.addAttribute("totalPages", productosPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);
        model.addAttribute("hasNext", productosPage.hasNext());
        model.addAttribute("hasPrevious", productosPage.hasPrevious());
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
            return "redirect:/admin/panel?error=imagen";
        }
        return "redirect:/admin/panel";
    }

    // ===============================================================
    // Mostrar formulario de edición
    // ===============================================================
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Producto producto = productoService.obtenerPorId(id).orElse(null);
        if (producto == null) {
            return "redirect:/admin/panel";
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
            return "redirect:/admin/panel?error=imagen";
        }
        return "redirect:/admin/panel";
    }

    // ===============================================================
    // Eliminar producto
    // ===============================================================
    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id) {
        Producto producto = productoService.obtenerPorId(id).orElse(null);
        if (producto == null) {
            return "redirect:/admin/panel";
        }
        try {
            // Eliminación lógica: el producto desaparece de tienda sin romper ventas históricas.
            productoService.eliminar(id);
            return "redirect:/admin/panel?success=eliminado";
        } catch (Exception ex) {
            return "redirect:/admin/panel?error=unknown";
        }
    }

   
    @PostMapping("/stock/{id}")
    public String actualizarStock(@PathVariable Long id,
                                  @RequestParam("cantidadCambio") int cantidadCambio) {
        productoService.actualizarStock(id, cantidadCambio);
        return "redirect:/admin/panel";
    }
}