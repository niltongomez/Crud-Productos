package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.DetalleVenta;
import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Entity.Venta;
import com.example.Sistema_de_venta.Repository.ProductoRepository;
import com.example.Sistema_de_venta.Repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;

    @Autowired
    public VentaServiceImpl(VentaRepository ventaRepository, ProductoRepository productoRepository) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public Venta guardar(Venta venta) {
        // Calcular total
        venta.calcularTotal();
        
        // Actualizar stock de productos
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            int nuevoStock = producto.getStockDisponible() - detalle.getCantidad();
            
            if (nuevoStock < 0) {
                throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
            }
            
            producto.setStockDisponible(nuevoStock);
            productoRepository.save(producto);
            
            // Asignar venta al detalle
            detalle.setVenta(venta);
        }
        
        return ventaRepository.save(venta);
    }

    @Override
    public List<Venta> obtenerTodas() {
        return ventaRepository.findAll();
    }

    @Override
    public Optional<Venta> obtenerPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
    public List<Venta> obtenerPorCliente(Long clienteId) {
        return ventaRepository.findByClienteId(clienteId);
    }

    @Override
    public List<Venta> obtenerPorEstado(String estado) {
        return ventaRepository.findByEstado(estado);
    }

    @Override
    public List<Venta> obtenerPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        return ventaRepository.findByFechaVentaBetween(inicio, fin);
    }

    @Override
    public Double obtenerTotalVentas() {
        Double total = ventaRepository.obtenerTotalVentas();
        return total != null ? total : 0.0;
    }

    @Override
    @Transactional
    public void cancelarVenta(Long id) {
        Optional<Venta> ventaOpt = ventaRepository.findById(id);
        if (ventaOpt.isPresent()) {
            Venta venta = ventaOpt.get();
            venta.setEstado("Cancelada");
            
            // Devolver stock
            for (DetalleVenta detalle : venta.getDetalles()) {
                Producto producto = detalle.getProducto();
                producto.setStockDisponible(producto.getStockDisponible() + detalle.getCantidad());
                productoRepository.save(producto);
            }
            
            ventaRepository.save(venta);
        }
    }
}
