package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.*;
import com.example.Sistema_de_venta.Service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.ISpringTemplateEngine;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private ISpringTemplateEngine templateEngine;

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        List<ItemCarrito> items = carritoService.obtenerCarrito(session);
        double subtotal = carritoService.calcularTotal(session);
        List<Cliente> clientes = clienteService.obtenerTodos();

        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("clientes", clientes);

        return "ventas/checkout";
    }

    @GetMapping("/carrito")
    public String verCarritoVentas(HttpSession session, Model model) {
        List<ItemCarrito> items = carritoService.obtenerCarrito(session);
        double subtotal = carritoService.calcularTotal(session);
        List<Cliente> clientes = clienteService.obtenerTodos();

        model.addAttribute("carrito", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("clientes", clientes);
        return "ventas/carrito";
    }


    @PostMapping("/procesar")
    public String procesarVenta(
            @RequestParam String nombreCompleto,
            @RequestParam String dni,
            @RequestParam(required = false) String telefono,
            @RequestParam(required = false) String email,
            @RequestParam String metodoPago,
            @RequestParam(required = false, defaultValue = "0") Double descuento,
            HttpSession session) {

        List<ItemCarrito> items = carritoService.obtenerCarrito(session);

        if (items == null || items.isEmpty()) {
            return "redirect:/carrito?error=carrito_vacio";
        }

        Cliente cliente = new Cliente();
        String[] nombres = nombreCompleto.trim().split(" ", 2);
        cliente.setNombre(nombres[0]);
        cliente.setApellido(nombres.length > 1 ? nombres[1] : "");
        cliente.setDni(dni);
        cliente.setTelefono(telefono != null ? telefono : "");
        cliente.setEmail(email != null ? email : "");
        cliente.setDireccion("No especificada");
        
        cliente = clienteService.guardar(cliente);

        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setMetodoPago(metodoPago);
        venta.setDescuento(descuento);

        List<DetalleVenta> detalles = new ArrayList<>();

        for (ItemCarrito item : items) {
            Producto producto = productoService.obtenerPorId(item.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecio());

            detalles.add(detalle);
        }

        venta.setDetalles(detalles);
        ventaService.guardar(venta);
        
        session.removeAttribute("carrito");
        
        return "redirect:/ventas/ticket/" + venta.getId() + "/pdf";
    }


    @GetMapping
    public String listarVentas(Model model) {
        List<Venta> ventas = ventaService.obtenerTodas();
        Double totalVentas = ventaService.obtenerTotalVentas();

        model.addAttribute("ventas", ventas);
        model.addAttribute("totalVentas", totalVentas == null ? 0.0 : totalVentas);

        return "ventas/lista_ventas";
    }

    @GetMapping("/ticket/{id}")
    public String verTicket(@PathVariable Long id, Model model) {
        Venta venta = ventaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
        model.addAttribute("venta", venta);
        return "ventas/ticket";
    }

    @GetMapping("/ticket/{id}/html")
    public String verTicketHtml(@PathVariable Long id, Model model) {
        Venta venta = ventaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
        model.addAttribute("venta", venta);
        return "ventas/ticket";
    }


    @GetMapping("/ticket/{id}/pdf")
    public ResponseEntity<byte[]> descargarTicketPdf(@PathVariable Long id, HttpServletRequest request) {
        try {
            Venta venta = ventaService.obtenerPorId(id)
                    .orElseThrow(() -> new RuntimeException("Venta no encontrada"));

            Context ctx = new Context();
            ctx.setVariable("venta", venta);
            String html = templateEngine.process("ventas/ticket", ctx);

            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                ITextRenderer renderer = new ITextRenderer();

                String baseUrl = UriComponentsBuilder.fromUriString(request.getRequestURL().toString())
                        .replacePath(request.getContextPath()).build().toString();

                renderer.setDocumentFromString(html, baseUrl);
                renderer.layout();
                renderer.createPDF(baos);

                byte[] pdfBytes = baos.toByteArray();
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("attachment", "recibo-" + venta.getId() + ".pdf");

                return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

            } catch (Exception pdfException) {
                System.err.println("Error generando PDF: " + pdfException.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Error al generar PDF: " + pdfException.getMessage()).getBytes());
            }
        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/cancelar/{id}")
    public String cancelarVenta(@PathVariable Long id) {
        ventaService.cancelarVenta(id);
        return "redirect:/ventas";
    }
}
