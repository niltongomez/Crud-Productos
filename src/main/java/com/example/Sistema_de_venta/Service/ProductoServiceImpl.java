package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.Producto;
import com.example.Sistema_de_venta.Repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Autowired
    public ProductoServiceImpl(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // ===============================================================
    // 1️⃣ Registrar nuevo producto
    // ===============================================================
    @Override
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    // ===============================================================
    // 2️⃣ Listar todos los productos
    // ===============================================================
    @Override
    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    // ===============================================================
    // 3️⃣ Obtener producto por ID
    // ===============================================================
    @Override
    public Optional<Producto> obtenerPorId(Long id) {
        return productoRepository.findById(id);
    }

    // ===============================================================
    // 4️⃣ Actualizar producto existente
    // ===============================================================
    @Override
    public Producto actualizar(Long id, Producto productoDetalles) {
        return productoRepository.findById(id).map(producto -> {
            producto.setNombre(productoDetalles.getNombre());
            producto.setCategoria(productoDetalles.getCategoria());
            producto.setTalla(productoDetalles.getTalla());
            producto.setColor(productoDetalles.getColor());
            producto.setDescripcion(productoDetalles.getDescripcion());
            producto.setPrecio(productoDetalles.getPrecio());
            producto.setStockDisponible(productoDetalles.getStockDisponible());
            // Solo actualizar imagen si viene una nueva
            if (productoDetalles.getImagen() != null) {
                producto.setImagen(productoDetalles.getImagen());
            }
            return productoRepository.save(producto);
        }).orElseGet(() -> {
            productoDetalles.setId(id);
            return productoRepository.save(productoDetalles);
        });
    }

    // ===============================================================
    // 5️⃣ Eliminar producto
    // ===============================================================
    @Override
    public void eliminar(Long id) {
        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
        }
    }

    // ===============================================================
    // 6️⃣ Búsqueda de productos por término
    // ===============================================================
    @Override
    public List<Producto> buscarProductos(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return obtenerTodos(); // Si no hay término de búsqueda, devolver todos los productos
        }
        return productoRepository.buscarPorTermino(termino.trim());
    }

    // ===============================================================
    // 7️⃣ Búsqueda con filtros avanzados
    // ===============================================================
    @Override
    public List<Producto> buscarConFiltros(String termino, String categoria, 
                                           java.math.BigDecimal precioMin, java.math.BigDecimal precioMax,
                                           Boolean soloEnStock, Boolean soloOfertas, String ordenamiento) {
        // Valores por defecto
        if (soloEnStock == null) soloEnStock = false;
        if (soloOfertas == null) soloOfertas = false;
        if (ordenamiento == null || ordenamiento.trim().isEmpty()) ordenamiento = "nombre_asc";
        
        // Limpiar strings vacíos a null para la consulta
        if (termino != null && termino.trim().isEmpty()) termino = null;
        if (categoria != null && categoria.trim().isEmpty()) categoria = null;
        
        return productoRepository.buscarConFiltros(
            termino, categoria, precioMin, precioMax, soloEnStock, soloOfertas, ordenamiento
        );
    }

    // ===============================================================
    // 8️⃣ Obtener categorías únicas
    // ===============================================================
    @Override
    public List<String> obtenerCategorias() {
        return productoRepository.findAll().stream()
                .map(Producto::getCategoria)
                .filter(categoria -> categoria != null && !categoria.trim().isEmpty())
                .distinct()
                .sorted()
                .toList();
    }

    // ===============================================================
    // 7️⃣ Actualizar stock (sumar o restar)
    // ===============================================================
    @Override
    public Producto actualizarStock(Long id, int cantidadCambio) {
        Optional<Producto> productoOpt = productoRepository.findById(id);

        if (productoOpt.isPresent()) {
            Producto producto = productoOpt.get();
            int nuevoStock = producto.getStockDisponible() + cantidadCambio;

            if (nuevoStock < 0) {
                throw new IllegalArgumentException("❌ No hay suficiente stock para realizar esta operación.");
            }

            producto.setStockDisponible(nuevoStock);
            return productoRepository.save(producto);
        } else {
            throw new IllegalArgumentException("❌ Producto no encontrado con ID: " + id);
        }
    }
}