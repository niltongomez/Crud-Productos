package com.example.Sistema_de_venta.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad Usuario - Representa un usuario del sistema
 * 
 * Esta clase almacena la información de los usuarios que pueden acceder al sistema.
 * Cada usuario tiene un nombre de usuario único, contraseña encriptada y un rol.
 */
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre de usuario para login (único)
     * Ejemplo: "admin", "vendedor1", "almacen"
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * Contraseña encriptada con BCrypt
     * NUNCA se guarda en texto plano por seguridad
     */
    @Column(nullable = false)
    private String password;

    /**
     * Nombre completo del usuario
     * Ejemplo: "Juan Pérez"
     */
    @Column(nullable = false, length = 100)
    private String nombreCompleto;

    /**
     * Email del usuario (opcional pero recomendado)
     */
    @Column(length = 100)
    private String email;

    /**
     * Rol del usuario en el sistema
     * Valores posibles:
     * - ROLE_ADMIN: Acceso total al sistema (panel administrativo)
     * - ROLE_VENDEDOR: Solo puede hacer ventas (panel administrativo)
     * - ROLE_ALMACENERO: Solo gestiona stock (panel administrativo)
     * - ROLE_CLIENTE: Clientes que compran en la tienda pública
     */
    @Column(nullable = false, length = 20)
    private String rol; // ROLE_ADMIN, ROLE_VENDEDOR, ROLE_ALMACENERO, ROLE_CLIENTE

    /**
     * Indica si el usuario está activo
     * Si es false, no puede hacer login
     */
    @Column(nullable = false)
    private Boolean activo = true;

    /**
     * Fecha de creación del usuario
     * Se establece automáticamente al crear
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha del último login
     * Se actualiza cada vez que el usuario inicia sesión
     */
    @Column(name = "ultimo_login")
    private LocalDateTime ultimoLogin;

    /**
     * Método que se ejecuta antes de guardar en la base de datos
     * Establece la fecha de creación automáticamente
     */
    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.activo == null) {
            this.activo = true;
        }
    }

    /**
     * Constructor personalizado para crear usuarios fácilmente
     */
    public Usuario(String username, String password, String nombreCompleto, String rol) {
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = true;
    }
}
