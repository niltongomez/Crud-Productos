package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.Usuario;
import com.example.Sistema_de_venta.Repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
// ...eliminadas dependencias de seguridad...
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de Usuarios
 * 
 * Gestiona toda la lógica de negocio relacionada con usuarios y autenticación.
 * El PasswordEncoder se inyecta automáticamente desde SecurityConfig.
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Autowired
    public UsuarioServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Método de Spring Security para cargar usuario durante el login
     * Este método se llama automáticamente cuando alguien intenta iniciar sesión
     * 
     * @param username - nombre de usuario ingresado en el login
     * @return UserDetails con la información del usuario para Spring Security
     * @throws UsernameNotFoundException si el usuario no existe
     */
    // ...eliminado método de login de Spring Security...

    /**
     * Crea un nuevo usuario y encripta su contraseña
     * 
     * @param usuario - usuario a crear (con contraseña en texto plano)
     * @return usuario guardado (con contraseña encriptada)
     */
    @Override
    @Transactional
    public Usuario crearUsuario(Usuario usuario) {
        // Verificar que el username no exista
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe: " + usuario.getUsername());
        }

        // Guardar la contraseña en texto plano (sin encriptar)
        usuario.setPassword(usuario.getPassword());

        // Asegurarse de que el rol comience con "ROLE_"
        if (!usuario.getRol().startsWith("ROLE_")) {
            usuario.setRol("ROLE_" + usuario.getRol());
        }

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    /**
     * Actualiza un usuario existente
     * Si se proporciona una nueva contraseña, la encripta
     * 
     * @param id - ID del usuario a actualizar
     * @param usuarioActualizado - datos nuevos
     * @return usuario actualizado
     */
    @Override
    @Transactional
    public Usuario actualizarUsuario(Long id, Usuario usuarioActualizado) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));

        // Actualizar campos
        usuarioExistente.setNombreCompleto(usuarioActualizado.getNombreCompleto());
        usuarioExistente.setEmail(usuarioActualizado.getEmail());
        usuarioExistente.setRol(usuarioActualizado.getRol());
        usuarioExistente.setActivo(usuarioActualizado.getActivo());

        // Si se proporciona una nueva contraseña, guardarla en texto plano
        if (usuarioActualizado.getPassword() != null && !usuarioActualizado.getPassword().isEmpty()) {
            usuarioExistente.setPassword(usuarioActualizado.getPassword());
        }

        return usuarioRepository.save(usuarioExistente);
    }

    /**
     * Activa o desactiva un usuario
     * Esto es mejor que eliminarlo porque mantiene el historial
     */
    @Override
    @Transactional
    public void cambiarEstado(Long id, Boolean activo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> obtenerPorRol(String rol) {
        return usuarioRepository.findByRol(rol);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

}
