package com.example.Sistema_de_venta.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de Spring Security
 * 
 * Define:
 * - Qué rutas son públicas y cuáles requieren autenticación
 * - Configuración del login
 * - Encoder de contraseñas
 * - Permisos por rol
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Configuración principal de seguridad
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Configuración de autorización de solicitudes
            .authorizeHttpRequests(auth -> auth
                // 🌐 RUTAS PÚBLICAS (sin autenticación)
                .requestMatchers(
                    "/",
                    "/tienda/**",
                    "/producto/**",
                    "/productos/**",
                    "/carrito/**",
                    "/ventas/checkout",
                    "/ventas/procesar",
                    "/ventas/ticket/**",
                    "/nosotros",
                    "/contacto",
                    "/admin-login",
                    "/login",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/**",
                    "/imagenes/**"
                ).permitAll()
                
                // 🔐 RUTAS PROTEGIDAS - Solo ADMIN
                .requestMatchers(
                    "/admin/dashboard",
                    "/admin/dashboard/**"
                ).hasAnyRole("ADMIN", "VENDEDOR", "ALMACENERO")

                .requestMatchers(
                    "/admin/**",
                    "/usuarios/**",
                    "/clientes/**",
                    "/ventas/**"
                ).hasRole("ADMIN")
                
                // 🔐 Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            
            // 📝 Configuración del formulario de login
            .formLogin(form -> form
                .loginPage("/login")              // Página personalizada de login
                .loginProcessingUrl("/login")     // URL donde se procesa el login
                .defaultSuccessUrl("/admin/panel", true) // Redirección después de login exitoso
                .failureUrl("/login?error=true")  // Redirección si falla el login
                .permitAll()
            )
            
            // 🚪 Configuración del logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            
            // 🔓 Manejo de acceso denegado
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso-denegado")
            );
        
        return http.build();
    }

    /**
     * Encoder de contraseñas usando BCrypt
     * BCrypt es un algoritmo seguro que añade sal automáticamente
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
