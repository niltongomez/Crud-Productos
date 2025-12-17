package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio de Usuarios
 * 
 * Define los métodos para gestionar usuarios en el sistema.
 * No depende de Spring Security en esta versión (autenticación deshabilitada).
 */
public interface UsuarioService {

    /**
     * Crea un nuevo usuario en el sistema
     * La contraseña se encripta automáticamente antes de guardar
     * 
     * @param usuario - usuario a crear
     * @return usuario guardado
     */
    Usuario crearUsuario(Usuario usuario);

    /**
     * Obtiene todos los usuarios del sistema
     * 
     * @return lista de todos los usuarios
     */
    List<Usuario> obtenerTodos();

    /**
     * Busca un usuario por su ID
     * 
     * @param id - identificador del usuario
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> obtenerPorId(Long id);

    /**
     * Busca un usuario por su nombre de usuario
     * 
     * @param username - nombre de usuario
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> obtenerPorUsername(String username);

    /**
     * Actualiza la información de un usuario
     * Si se cambia la contraseña, se encripta automáticamente
     * 
     * @param id - ID del usuario a actualizar
     * @param usuarioActualizado - datos nuevos
     * @return usuario actualizado
     */
    Usuario actualizarUsuario(Long id, Usuario usuarioActualizado);

    /**
     * Cambia el estado activo/inactivo de un usuario
     * No se elimina físicamente, solo se desactiva
     * 
     * @param id - ID del usuario
     * @param activo - true para activar, false para desactivar
     */
    void cambiarEstado(Long id, Boolean activo);

    /**
     * Elimina un usuario del sistema
     * 
     * @param id - ID del usuario a eliminar
     */
    void eliminar(Long id);

    /**
     * Obtiene usuarios por rol
     * 
     * @param rol - rol a buscar
     * @return lista de usuarios con ese rol
     */
    List<Usuario> obtenerPorRol(String rol);

    /**
     * Verifica si un username ya está en uso
     * 
     * @param username - username a verificar
     * @return true si ya existe
     */
    boolean existeUsername(String username);

    // Nota: método de login/último acceso eliminado porque el sistema no utiliza autenticación.
}
