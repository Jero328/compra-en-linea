package com.tienda.model;

import jakarta.persistence.*;

/**
 * Entidad JPA que representa un item en el carrito de compras.
 * 
 * Un ItemCarrito vincula un producto específico con una cantidad determinada.
 * Puede estar en dos estados:
 * - En el carrito activo (pedidoId = null)
 * - Asignado a un pedido cerrado (pedidoId = ID del pedido)
 */
@Entity
@Table(name = "items_carrito")
public class ItemCarrito {
    
    /**
     * Identificador único del item en el carrito.
     * Se genera automáticamente por la base de datos.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Producto asociado a este item del carrito.
     * Relación Many-to-One: muchos items pueden referenciar el mismo producto.
     * Se carga eagerly para tener siempre disponible la información del producto.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    
    /**
     * Cantidad del producto en este item del carrito.
     * Debe ser siempre mayor a 0.
     */
    @Column(nullable = false)
    private int cantidad;
    
    /**
     * ID del pedido al que pertenece este item.
     * - null: el item está en el carrito activo
     * - valor numérico: el item pertenece a un pedido cerrado
     */
    @Column(name = "pedido_id")
    private Integer pedidoId;

    /**
     * Constructor por defecto requerido por JPA.
     */
    public ItemCarrito() { }

    /**
     * Constructor para crear un nuevo item del carrito.
     * El pedidoId se inicializa como null (item en carrito activo).
     * 
     * @param producto el producto a agregar al carrito
     * @param cantidad la cantidad del producto (debe ser > 0)
     */
    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    // Métodos getter para acceder a los campos
    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public Integer getPedidoId() { return pedidoId; }

    // Métodos setter para modificar los campos
    public void setId(Long id) { this.id = id; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setPedidoId(Integer pedidoId) { this.pedidoId = pedidoId; }

    /**
     * Calcula el subtotal de este item del carrito.
     * Subtotal = precio del producto × cantidad
     * 
     * @return el subtotal calculado
     */
    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    @Override
    public String toString() {
        return "ItemCarrito{" +
                "producto=" + producto +
                ", cantidad=" + cantidad +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}