package com.tienda.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entidad JPA que representa un producto en el catálogo de la tienda.
 * 
 * Esta clase mapea la tabla 'productos' en la base de datos y contiene
 * toda la información básica de un producto: identificador, nombre,
 * categoría y precio.
 */
@Entity
@Table(name = "productos")
public class Producto {
    
    /**
     * Identificador único del producto.
     * Se usa como clave primaria en la base de datos.
     * Debe ser proporcionado manualmente (no es auto-generado).
     */
    @Id
    @NotNull
    private Integer id;
    
    /**
     * Nombre descriptivo del producto.
     * Campo obligatorio que no puede estar vacío.
     */
    @Column(nullable = false)
    @NotBlank
    private String nombre;
    
    /**
     * Categoría a la que pertenece el producto.
     * Ejemplos: "Electrónica", "Ropa", "Hogar"
     * Campo obligatorio que no puede estar vacío.
     */
    @Column(nullable = false)
    @NotBlank
    private String categoria;
    
    /**
     * Precio del producto en pesos colombianos.
     * Debe ser mayor o igual a 0 (no se permiten precios negativos).
     */
    @Column(nullable = false)
    @Min(0)
    private double precio;

    /**
     * Constructor por defecto requerido por JPA.
     */
    public Producto() { }

    /**
     * Constructor con todos los campos para crear un producto completo.
     * 
     * @param id identificador único del producto
     * @param nombre nombre descriptivo del producto
     * @param categoria categoría del producto
     * @param precio precio del producto (debe ser >= 0)
     */
    public Producto(Integer id, String nombre, String categoria, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
    }

    // Métodos getter para acceder a los campos
    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }

    // Métodos setter para modificar los campos
    public void setId(Integer id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setPrecio(double precio) { this.precio = precio; }

    /**
     * Representación en cadena del producto para debugging y logging.
     * 
     * @return cadena con todos los campos del producto
     */
    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", precio=" + precio +
                '}';
    }
}