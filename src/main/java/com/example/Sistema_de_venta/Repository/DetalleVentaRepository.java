package com.example.Sistema_de_venta.Repository;

import com.example.Sistema_de_venta.Entity.DetalleVenta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {
    List<DetalleVenta> findByVentaId(Long ventaId);

    @Query("SELECT d.producto.nombre, SUM(d.cantidad) " +
           "FROM DetalleVenta d " +
           "WHERE d.venta.estado = 'Completada' " +
           "GROUP BY d.producto.id, d.producto.nombre " +
           "ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> obtenerTopProductosVendidos(Pageable pageable);
}
