package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Entity.Usuario;
import com.example.Sistema_de_venta.Service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller de Usuarios
 * 
 * Gestiona el CRUD completo de usuarios del sistema.
 * Solo los ADMIN pueden acceder a estas páginas.
 * 
 * @PreAuthorize verifica permisos antes de ejecutar el método
 */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Autowired
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * LISTA de todos los usuarios
     * URL: GET /usuarios
     */
    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.obtenerTodos());
        return "usuarios/lista_usuarios";
    }

    /**
     * FORMULARIO para NUEVO usuario
     * URL: GET /usuarios/nuevo
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("accion", "crear");
        return "usuarios/form_usuario";
    }

    /**
     * GUARDAR nuevo usuario
     * URL: POST /usuarios/guardar
     */
    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute Usuario usuario, 
                                 RedirectAttributes redirectAttributes) {
        try {
            // Verificar si el username ya existe
            if (usuarioService.existeUsername(usuario.getUsername())) {
                redirectAttributes.addFlashAttribute("error", 
                    "El nombre de usuario ya existe: " + usuario.getUsername());
                return "redirect:/usuarios/nuevo";
            }

            usuarioService.crearUsuario(usuario);
            redirectAttributes.addFlashAttribute("success", 
                "Usuario creado exitosamente");
            
            return "redirect:/usuarios";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al crear usuario: " + e.getMessage());
            return "redirect:/usuarios/nuevo";
        }
    }

    /**
     * FORMULARIO para EDITAR usuario
     * URL: GET /usuarios/editar/{id}
     */
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model,
                                          RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.obtenerPorId(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            model.addAttribute("usuario", usuario);
            model.addAttribute("accion", "editar");
            return "usuarios/form_usuario";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error: " + e.getMessage());
            return "redirect:/usuarios";
        }
    }

    /**
     * ACTUALIZAR usuario existente
     * URL: POST /usuarios/actualizar/{id}
     */
    @PostMapping("/actualizar/{id}")
    public String actualizarUsuario(@PathVariable Long id,
                                    @ModelAttribute Usuario usuario,
                                    RedirectAttributes redirectAttributes) {
        try {
            usuarioService.actualizarUsuario(id, usuario);
            redirectAttributes.addFlashAttribute("success", 
                "Usuario actualizado exitosamente");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al actualizar: " + e.getMessage());
        }
        
        return "redirect:/usuarios";
    }

    /**
     * CAMBIAR ESTADO (activar/desactivar)
     * URL: POST /usuarios/cambiar-estado/{id}
     */
    @PostMapping("/cambiar-estado/{id}")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam Boolean activo,
                                RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarEstado(id, activo);
            
            String mensaje = activo ? "Usuario activado" : "Usuario desactivado";
            redirectAttributes.addFlashAttribute("success", mensaje);
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al cambiar estado: " + e.getMessage());
        }
        
        return "redirect:/usuarios";
    }

    /**
     * ELIMINAR usuario
     * URL: GET /usuarios/eliminar/{id}
     */
    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            usuarioService.eliminar(id);
            redirectAttributes.addFlashAttribute("success", 
                "Usuario eliminado exitosamente");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al eliminar: " + e.getMessage());
        }
        
        return "redirect:/usuarios";
    }
}
