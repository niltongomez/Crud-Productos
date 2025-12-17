package com.example.Sistema_de_venta.Repository;

import com.example.Sistema_de_venta.Entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para la entidad Usuario
 * 
 * Proporciona métodos para interactuar con la tabla usuarios en la base de datos.
 * Spring Data JPA genera automáticamente las consultas SQL.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca un usuario por su nombre de usuario
     * Usado en el proceso de login
     * 
     * @param username - nombre de usuario
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> findByUsername(String username);

    /**
     * Busca un usuario por su email
     * Útil para recuperación de contraseña
     * 
     * @param email - correo electrónico
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Obtiene todos los usuarios con un rol específico
     * Ejemplo: obtener todos los VENDEDORES
     * 
     * @param rol - rol a buscar (ROLE_ADMIN, ROLE_VENDEDOR, etc.)
     * @return Lista de usuarios con ese rol
     */
    List<Usuario> findByRol(String rol);

    /**
     * Obtiene solo los usuarios activos
     * 
     * @param activo - true para obtener usuarios activos
     * @return Lista de usuarios activos
     */
    List<Usuario> findByActivo(Boolean activo);

    /**
     * Verifica si existe un usuario con ese username
     * Útil para validar antes de crear uno nuevo
     * 
     * @param username - nombre de usuario a verificar
     * @return true si ya existe
     */
    boolean existsByUsername(String username);

    /**
     * Verifica si existe un usuario con ese email
     * 
     * @param email - correo a verificar
     * @return true si ya existe
     */
    boolean existsByEmail(String email);
}
