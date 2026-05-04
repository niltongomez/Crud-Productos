package com.example.Sistema_de_venta.Config;

import com.example.Sistema_de_venta.Entity.Usuario;
import com.example.Sistema_de_venta.Repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

/**
 * Inicializador de datos
 * Crea un usuario administrador por defecto si no existe
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UsuarioRepository usuarioRepository, 
                                     PasswordEncoder passwordEncoder) {
        return args -> {
            // Verificar si existe el usuario admin
            if (!usuarioRepository.existsByUsername("admin")) {
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123")); // Contraseña por defecto
                admin.setNombreCompleto("Administrador del Sistema");
                admin.setEmail("admin@cmestilos.com");
                admin.setRol("ROLE_ADMIN");
                admin.setActivo(true);
                admin.setFechaCreacion(LocalDateTime.now());
                
                usuarioRepository.save(admin);
                
                System.out.println("========================================");
                System.out.println("✅ USUARIO ADMIN CREADO");
                System.out.println("========================================");
                System.out.println("👤 Usuario: admin");
                System.out.println("🔑 Contraseña: admin123");
                System.out.println("========================================");
                System.out.println("⚠️  CAMBIA ESTA CONTRASEÑA EN PRODUCCIÓN");
                System.out.println("========================================");
            } else {
                System.out.println("ℹ️  Usuario admin ya existe en la base de datos");
            }
        };
    }
}
