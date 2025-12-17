package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.ItemCarrito;
import com.example.Sistema_de_venta.Entity.Producto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CarritoService {

    private static final String CARRITO_SESSION_KEY = "carrito";

    @SuppressWarnings("unchecked")
    public List<ItemCarrito> obtenerCarrito(HttpSession session) {
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute(CARRITO_SESSION_KEY);
        
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(CARRITO_SESSION_KEY, carrito);
        }
        
        return carrito;
    }

    public boolean agregarProducto(HttpSession session, Producto producto, Integer cantidad) {
        if (producto.getStockDisponible() < cantidad) {
            return false;
        }

        List<ItemCarrito> carrito = obtenerCarrito(session);

        ItemCarrito itemExistente = carrito.stream()
                .filter(item -> item.getProductoId().equals(producto.getId()))
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {
            int nuevaCantidad = itemExistente.getCantidad() + cantidad;
            
            if (nuevaCantidad > producto.getStockDisponible()) {
                return false;
            }
            
            itemExistente.setCantidad(nuevaCantidad);
        } else {
            ItemCarrito nuevoItem = new ItemCarrito(producto, cantidad);
            carrito.add(nuevoItem);
        }

        session.setAttribute(CARRITO_SESSION_KEY, carrito);
        return true;
    }

    public boolean actualizarCantidad(HttpSession session, Long productoId, Integer nuevaCantidad) {
        List<ItemCarrito> carrito = obtenerCarrito(session);

        ItemCarrito item = carrito.stream()
                .filter(i -> i.getProductoId().equals(productoId))
                .findFirst()
                .orElse(null);

        if (item != null) {
            if (nuevaCantidad > item.getStockDisponible()) {
                return false;
            }

            if (nuevaCantidad <= 0) {
                carrito.remove(item);
            } else {
                item.setCantidad(nuevaCantidad);
            }

            session.setAttribute(CARRITO_SESSION_KEY, carrito);
            return true;
        }

        return false;
    }

    public void eliminarProducto(HttpSession session, Long productoId) {
        List<ItemCarrito> carrito = obtenerCarrito(session);
        carrito.removeIf(item -> item.getProductoId().equals(productoId));
        session.setAttribute(CARRITO_SESSION_KEY, carrito);
    }

    public void eliminarProductoPorIndice(HttpSession session, int indice) {
        List<ItemCarrito> carrito = obtenerCarrito(session);
        if (indice >= 0 && indice < carrito.size()) {
            carrito.remove(indice);
            session.setAttribute(CARRITO_SESSION_KEY, carrito);
        }
    }

    public void vaciarCarrito(HttpSession session) {
        session.removeAttribute(CARRITO_SESSION_KEY);
    }

    public Double calcularTotal(HttpSession session) {
        List<ItemCarrito> carrito = obtenerCarrito(session);
        return carrito.stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
    }

    public int contarItems(HttpSession session) {
        return obtenerCarrito(session).size();
    }

    public int contarProductos(HttpSession session) {
        List<ItemCarrito> carrito = obtenerCarrito(session);
        return carrito.stream()
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }
}
