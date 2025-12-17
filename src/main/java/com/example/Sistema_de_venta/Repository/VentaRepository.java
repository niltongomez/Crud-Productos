package com.example.Sistema_de_venta.Repository;

import com.example.Sistema_de_venta.Entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    List<Venta> findByClienteId(Long clienteId);
    List<Venta> findByEstado(String estado);
    List<Venta> findByFechaVentaBetween(LocalDateTime inicio, LocalDateTime fin);
    
    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.estado = 'Completada'")
    Double obtenerTotalVentas();
}
