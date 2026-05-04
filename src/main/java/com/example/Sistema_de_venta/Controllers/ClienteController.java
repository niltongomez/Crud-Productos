package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.Cliente;
import com.example.Sistema_de_venta.Service.ClienteService;
import com.example.Sistema_de_venta.Service.ReniecService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final ReniecService reniecService;

    public ClienteController(ClienteService clienteService, ReniecService reniecService) {
        this.clienteService = clienteService;
        this.reniecService = reniecService;
    }

    // Listar todos los clientes
    @GetMapping
    public String listarClientes(Model model) {
        model.addAttribute("clientes", clienteService.obtenerTodos());
        return "clientes/lista_clientes";
    }

    // Mostrar formulario para nuevo cliente
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("accion", "crear");
        return "clientes/form_cliente";
    }

    // Guardar nuevo cliente
    @PostMapping("/guardar")
    public String guardarCliente(@ModelAttribute Cliente cliente) {
        clienteService.guardar(cliente);
        return "redirect:/clientes";
    }

    // Mostrar formulario de edición
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        model.addAttribute("cliente", cliente);
        model.addAttribute("accion", "editar");
        return "clientes/form_cliente";
    }

    // Actualizar cliente
    @PostMapping("/actualizar/{id}")
    public String actualizarCliente(@PathVariable Long id, @ModelAttribute Cliente cliente) {
        clienteService.actualizar(id, cliente);
        return "redirect:/clientes";
    }

    // Eliminar cliente
    @GetMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id) {
        clienteService.eliminar(id);
        return "redirect:/clientes";
    }

    // Ver detalle del cliente con historial de compras
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        Cliente cliente = clienteService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        model.addAttribute("cliente", cliente);
        return "clientes/detalle_cliente";
    }

    // Endpoint API REST para consultar DNI en RENIEC
    @GetMapping("/api/consultar-dni/{dni}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> consultarDni(@PathVariable String dni) {
        // Validar que el DNI tenga 8 dígitos
        if (dni == null || !dni.matches("\\d{8}")) {
            return ResponseEntity.badRequest().body(Map.of("error", "DNI inválido. Debe tener 8 dígitos."));
        }

        Map<String, String> datos = reniecService.consultarDni(dni);
        
        if (datos != null) {
            return ResponseEntity.ok(datos);
        } else {
            return ResponseEntity.status(404).body(Map.of("error", "No se encontraron datos para el DNI proporcionado."));
        }
    }
}
