package com.example.Sistema_de_venta.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "productos")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String categoria;
    private String talla;
    private String color;
    private double precio;
    private String descripcion;
    private int stockDisponible;
    private String imagen;
    private double descuento;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
    
    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = true, updatable = false)
    private LocalDateTime fechaCreacion;
    
    public String getImagenUrl() {
        if (imagen != null && !imagen.trim().isEmpty()) {
            return "/uploads/productos/" + imagen;
        }
        return "https://via.placeholder.com/300x300?text=Sin+Imagen";
    }
    
    public String getEstadoStock() {
        if (stockDisponible <= 0) {
            return "AGOTADO";
        } else if (stockDisponible <= 5) {
            return "POCO STOCK";
        } else {
            return "DISPONIBLE";
        }
    }
    
    public boolean isDisponible() {
        return stockDisponible > 0;
    }
}

