package com.example.Sistema_de_venta.Config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de propiedades de la aplicación
 * Habilita el scanning y validación de propiedades personalizadas
 */
@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class ConfigurationPropertiesConfig {
    // La anotación @EnableConfigurationProperties habilita la procesamiento de AppProperties
}
