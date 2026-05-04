package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.Producto;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductoService {
    Producto guardar(Producto producto);              // Registrar nuevos productos
    List<Producto> obtenerTodos();                    // Visualizar catálogo
    Optional<Producto> obtenerPorId(Long id);         // Obtener producto por ID
    Producto actualizar(Long id, Producto producto);  // Modificar información
    void eliminar(Long id);
    
    // Búsqueda de productos
    List<Producto> buscarProductos(String termino);   // Buscar por nombre, descripción, categoría
    
    // Filtros y ordenamiento avanzado
    List<Producto> buscarConFiltros(
        String termino,
        String categoria, 
        BigDecimal precioMin,
        BigDecimal precioMax,
        Boolean soloEnStock,
        Boolean soloOfertas,
        String ordenamiento
    );
    
    // Obtener categorías únicas
    List<String> obtenerCategorias();
    
    // Lógica de negocio para Control de Stock
    /**
     * Actualiza el stock de un producto.
     * @param id El ID del producto.
     * @param cantidadCambio Cantidad a sumar (reposición) o restar (venta).
     * @return El Producto actualizado.
     */
    Producto actualizarStock(Long id, int cantidadCambio);

    // Paginación para paneles con muchos productos
    Page<Producto> obtenerPagina(int page, int size);
}
