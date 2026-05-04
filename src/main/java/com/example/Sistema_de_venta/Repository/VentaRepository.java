package com.example.Sistema_de_venta.Repository;

import com.example.Sistema_de_venta.Entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    List<Venta> findByClienteId(Long clienteId);
    List<Venta> findByEstado(String estado);
    List<Venta> findByFechaVentaBetween(LocalDateTime inicio, LocalDateTime fin);

    Long countByEstadoAndFechaVentaBetween(String estado, LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE v.estado = :estado AND v.fechaVenta BETWEEN :inicio AND :fin")
    Double sumTotalByEstadoAndFechaVentaBetween(
        @Param("estado") String estado,
        @Param("inicio") LocalDateTime inicio,
        @Param("fin") LocalDateTime fin
    );

    @Query("SELECT FUNCTION('DATE', v.fechaVenta), COALESCE(SUM(v.total), 0) " +
       "FROM Venta v " +
       "WHERE v.estado = :estado AND v.fechaVenta BETWEEN :inicio AND :fin " +
       "GROUP BY FUNCTION('DATE', v.fechaVenta)")
    List<Object[]> obtenerVentasAgrupadasPorDia(
        @Param("estado") String estado,
        @Param("inicio") LocalDateTime inicio,
        @Param("fin") LocalDateTime fin
    );

    @Query("SELECT FUNCTION('DATE_FORMAT', v.fechaVenta, '%Y-%m'), COALESCE(SUM(v.total), 0) " +
       "FROM Venta v " +
       "WHERE v.estado = :estado AND v.fechaVenta BETWEEN :inicio AND :fin " +
       "GROUP BY FUNCTION('DATE_FORMAT', v.fechaVenta, '%Y-%m')")
    List<Object[]> obtenerVentasAgrupadasPorMes(
        @Param("estado") String estado,
        @Param("inicio") LocalDateTime inicio,
        @Param("fin") LocalDateTime fin
    );
    
    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.estado = 'Completada'")
    Double obtenerTotalVentas();
}
