package com.example.Sistema_de_venta.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * ITEM DEL CARRITO DE COMPRAS
 * ============================
 * 
 * Esta clase NO es una entidad de base de datos.
 * Representa un producto agregado al carrito de compras TEMPORAL.
 * 
 * El carrito se guarda en la sesión del navegador (HttpSession)
 * y desaparece cuando el cliente cierra el navegador o expira la sesión.
 * 
 * ¿Por qué no es una entidad?
 * - El carrito es temporal (no necesita guardarse en BD)
 * - Solo existe mientras el cliente navega
 * - Al confirmar la compra, se convierte en una Venta real
 * 
 * Implementa Serializable para poder guardarse en la sesión HTTP
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarrito implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID del producto (referencia a la tabla productos)
     */
    private Long productoId;

    /**
     * Nombre del producto (guardado para mostrar sin consultar BD)
     */
    private String nombre;

    /**
     * Precio unitario del producto
     */
    private Double precio;

    /**
     * Cantidad de unidades que el cliente quiere comprar
     */
    private Integer cantidad;

    /**
     * URL de la imagen del producto
     */
    private String imagen;

    /**
     * Stock disponible (para validar que no se pase)
     */
    private Integer stockDisponible;

    /**
     * Calcula el subtotal de este item (precio × cantidad)
     * 
     * Ejemplo:
     * - Precio: $50.00
     * - Cantidad: 3
     * - Subtotal: $150.00
     * 
     * @return El subtotal calculado
     */
    public Double getSubtotal() {
        return precio * cantidad;
    }

    /**
     * Constructor simplificado para crear un item desde un Producto
     * 
     * @param producto El producto a agregar al carrito
     * @param cantidad La cantidad deseada
     */
    public ItemCarrito(Producto producto, Integer cantidad) {
        this.productoId = producto.getId();
        this.nombre = producto.getNombre();
        this.precio = producto.getPrecio();
        this.cantidad = cantidad;
        this.imagen = producto.getImagen();
        this.stockDisponible = producto.getStockDisponible();
    }
}
