package com.example.Sistema_de_venta.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(name = "fecha_venta")
    private LocalDateTime fechaVenta;

    @Column(name = "total")
    private Double total;

    @Column(name = "descuento")
    private Double descuento = 0.0;

    @Column(name = "subtotal")
    private Double subtotal;

    @Column(name = "metodo_pago")
    private String metodoPago; // Efectivo, Tarjeta, Transferencia

    @Column(name = "estado")
    private String estado; // Completada, Cancelada, Pendiente

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaVenta = LocalDateTime.now();
        if (estado == null) {
            estado = "Completada";
        }
    }

    // Método para calcular el total
    public void calcularTotal() {
        this.subtotal = detalles.stream()
                .mapToDouble(detalle -> detalle.getPrecioUnitario() * detalle.getCantidad())
                .sum();
        this.total = this.subtotal - (this.descuento != null ? this.descuento : 0.0);
    }
}
