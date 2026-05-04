package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.ItemCarrito;
import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Service.CarritoService;
import com.example.Sistema_de_venta.Service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        List<ItemCarrito> items = carritoService.obtenerCarrito(session);
        Double total = carritoService.calcularTotal(session);

        model.addAttribute("items", items);
        model.addAttribute("total", total);

        return "tienda/carrito";
    }

    @PostMapping("/agregar/{productoId}")
    public String agregarAlCarrito(
            @PathVariable Long productoId,
            @RequestParam(defaultValue = "1") Integer cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Producto> productoOpt = productoService.obtenerPorId(productoId);

        if (productoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/tienda";
        }

        Producto producto = productoOpt.get();
        boolean agregado = carritoService.agregarProducto(session, producto, cantidad);

        if (agregado) {
            redirectAttributes.addFlashAttribute("success", "Producto agregado al carrito");
        } else {
            redirectAttributes.addFlashAttribute("error", "Stock insuficiente");
        }

        return "redirect:/tienda";
    }

    @PostMapping(value = "/ajax/agregar/{productoId}")
    @ResponseBody
    public Map<String, Object> agregarAlCarritoAjax(
            @PathVariable Long productoId,
            @RequestParam(defaultValue = "1") Integer cantidad,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        Optional<Producto> productoOpt = productoService.obtenerPorId(productoId);

        if (productoOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Producto no encontrado");
            return response;
        }

        Producto producto = productoOpt.get();
        boolean agregado = carritoService.agregarProducto(session, producto, cantidad);

        int cantidadProducto = carritoService.obtenerCarrito(session).stream()
            .filter(item -> item.getProductoId().equals(productoId))
            .mapToInt(ItemCarrito::getCantidad)
            .sum();

        response.put("success", agregado);
        response.put("message", agregado ? "Producto agregado al carrito" : "Stock insuficiente");
        response.put("cartCount", carritoService.contarProductos(session));
        response.put("productQuantity", cantidadProducto);
        response.put("addedDelta", agregado ? cantidad : 0);

        return response;
    }


    @PostMapping("/actualizar/{productoId}")
    public String actualizarCantidad(
            @PathVariable Long productoId,
            @RequestParam Integer cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        boolean actualizado = carritoService.actualizarCantidad(session, productoId, cantidad);
        String mensaje = actualizado ? "Cantidad actualizada" : "Stock insuficiente";
        String tipo = actualizado ? "success" : "error";
        
        redirectAttributes.addFlashAttribute(tipo, mensaje);
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar/{productoId}")
    public String eliminarProducto(
            @PathVariable Long productoId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        carritoService.eliminarProducto(session, productoId);
        redirectAttributes.addFlashAttribute("success", "Producto eliminado");
        return "redirect:/carrito";
    }

    @PostMapping("/vaciar")
    public String vaciarCarrito(HttpSession session, RedirectAttributes redirectAttributes) {
        carritoService.vaciarCarrito(session);
        redirectAttributes.addFlashAttribute("success", "Carrito vaciado");
        return "redirect:/carrito";
    }
}
