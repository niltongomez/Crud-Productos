package com.example.Sistema_de_venta.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.stereotype.Component;

/**
 * Propiedades personalizadas de la aplicación
 * Permite una validación y documentación automática de las configuraciones
 */
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    @NestedConfigurationProperty
    private Upload upload;
    
    @NestedConfigurationProperty
    private Reniec reniec;

    public static class Upload {
        private String path;

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }

    public static class Reniec {
        private Api api;

        public Api getApi() {
            return api;
        }

        public void setApi(Api api) {
            this.api = api;
        }

        public static class Api {
            private String token;

            public String getToken() {
                return token;
            }

            public void setToken(String token) {
                this.token = token;
            }
        }
    }

    public Upload getUpload() {
        return upload;
    }

    public void setUpload(Upload upload) {
        this.upload = upload;
    }

    public Reniec getReniec() {
        return reniec;
    }

    public void setReniec(Reniec reniec) {
        this.reniec = reniec;
    }
}
