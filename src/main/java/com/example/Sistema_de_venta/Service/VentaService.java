package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.Venta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VentaService {
    Venta guardar(Venta venta);
    List<Venta> obtenerTodas();
    Optional<Venta> obtenerPorId(Long id);
    List<Venta> obtenerPorCliente(Long clienteId);
    List<Venta> obtenerPorEstado(String estado);
    List<Venta> obtenerPorFecha(LocalDateTime inicio, LocalDateTime fin);
    Double obtenerTotalVentas();
    void cancelarVenta(Long id);
}
