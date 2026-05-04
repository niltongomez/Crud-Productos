package com.example.Sistema_de_venta.Repository;

import com.example.Sistema_de_venta.Entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Query("SELECT p FROM Producto p WHERE p.activo = true OR p.activo IS NULL")
    Page<Producto> findActivos(Pageable pageable);

    // JpaRepository provides:
    // - save(Producto) -> for Registrar (Crear) and Modificar
    // - findById(Long) -> for Buscar (Ver individual)
    // - findAll() -> for Visualizar catálogo
    // - deleteById(Long) -> for Eliminar productos
    
    // Búsqueda de productos por nombre, descripción o categoría
    @Query("SELECT p FROM Producto p WHERE " +
           "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.categoria) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Producto> buscarPorTermino(@Param("termino") String termino);
    
    // Filtros por categoría
    List<Producto> findByCategoriaIgnoreCase(String categoria);
    
    // Filtros por rango de precio
    List<Producto> findByPrecioBetween(BigDecimal precioMin, BigDecimal precioMax);
    
    // Filtros por stock
    List<Producto> findByStockDisponibleGreaterThan(Integer stock);
    
    // Productos en oferta
    List<Producto> findByDescuentoGreaterThan(Integer descuento);
    
    // Consulta compleja para filtros combinados
    @Query("SELECT p FROM Producto p WHERE " +
           "(:termino IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.categoria) LIKE LOWER(CONCAT('%', :termino, '%'))) AND " +
           "(:categoria IS NULL OR LOWER(p.categoria) = LOWER(:categoria)) AND " +
           "(:precioMin IS NULL OR p.precio >= :precioMin) AND " +
           "(:precioMax IS NULL OR p.precio <= :precioMax) AND " +
           "(:soloEnStock = false OR p.stockDisponible > 0) AND " +
           "(:soloOfertas = false OR p.descuento > 0) " +
           "ORDER BY " +
           "CASE WHEN :ordenamiento = 'precio_asc' THEN p.precio END ASC, " +
           "CASE WHEN :ordenamiento = 'precio_desc' THEN p.precio END DESC, " +
           "CASE WHEN :ordenamiento = 'nombre_asc' THEN p.nombre END ASC, " +
           "CASE WHEN :ordenamiento = 'nombre_desc' THEN p.nombre END DESC, " +
           "CASE WHEN :ordenamiento = 'stock_desc' THEN p.stockDisponible END DESC, " +
           "p.id ASC")
    List<Producto> buscarConFiltros(
        @Param("termino") String termino,
        @Param("categoria") String categoria,
        @Param("precioMin") BigDecimal precioMin,
        @Param("precioMax") BigDecimal precioMax,
        @Param("soloEnStock") Boolean soloEnStock,
        @Param("soloOfertas") Boolean soloOfertas,
        @Param("ordenamiento") String ordenamiento
    );
}
