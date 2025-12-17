package com.example.Sistema_de_venta.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "cupones")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", unique = true, nullable = false)
    private String codigo; // Ej: "PRIMERA60", "CYBER25"

    @Column(name = "descripcion")
    private String descripcion; // Descripción del cupón

    @Column(name = "tipo_descuento")
    @Enumerated(EnumType.STRING)
    private TipoDescuento tipoDescuento; // PORCENTAJE o FIJO

    @Column(name = "valor_descuento")
    private Double valorDescuento; // 60.0 para 60% o 15.50 para $15.50 fijo

    @Column(name = "monto_minimo")
    private Double montoMinimo = 0.0; // Monto mínimo de compra

    @Column(name = "usos_maximos")
    private Integer usosMaximos; // Cantidad máxima de usos (null = ilimitado)

    @Column(name = "usos_actuales")
    private Integer usosActuales = 0; // Cuántas veces se ha usado

    @Column(name = "solo_primer_pedido")
    private Boolean soloPrimerPedido = false; // Solo para clientes nuevos

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    public enum TipoDescuento {
        PORCENTAJE,
        FIJO
    }

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (fechaInicio == null) {
            fechaInicio = LocalDateTime.now();
        }
    }

    // Métodos de utilidad
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        return activo && 
               now.isAfter(fechaInicio) && 
               (fechaFin == null || now.isBefore(fechaFin)) &&
               (usosMaximos == null || usosActuales < usosMaximos);
    }

    public Double calcularDescuento(Double montoCompra) {
        if (!isValid() || montoCompra < montoMinimo) {
            return 0.0;
        }

        if (tipoDescuento == TipoDescuento.PORCENTAJE) {
            return montoCompra * (valorDescuento / 100.0);
        } else {
            return Math.min(valorDescuento, montoCompra);
        }
    }

    public void incrementarUso() {
        this.usosActuales++;
    }
}