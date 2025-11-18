package com.tienda.usecase;

import com.tienda.model.Producto;
import com.tienda.service.ProductoService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductoUseCase {
    
    private final ProductoService productoService;
    
    public ProductoUseCase(ProductoService productoService) {
        this.productoService = productoService;
    }
    
    public List<Producto> obtenerCatalogo() {
        return productoService.listar();
    }
    
    public Optional<Producto> buscarProductoPorId(int id) {
        return productoService.porId(id);
    }
    
    public Producto crearProducto(Producto producto) {
        validarProducto(producto);
        if (productoService.existeId(producto.getId())) {
            throw new IllegalArgumentException("Ya existe un producto con ese ID");
        }
        return productoService.crear(producto);
    }
    
    public Producto actualizarProducto(int id, Producto producto) {
        if (!productoService.existeId(id)) {
            throw new IllegalArgumentException("Producto no encontrado");
        }
        validarProducto(producto);
        return productoService.actualizar(id, producto);
    }
    
    public void eliminarProducto(int id) {
        if (!productoService.existeId(id)) {
            throw new IllegalArgumentException("Producto no encontrado");
        }
        productoService.eliminar(id);
    }
    
    public List<Producto> buscarPorCategoria(String categoria) {
        return productoService.porCategoria(categoria);
    }
    
    public List<Producto> buscarPorPrecioMayorA(double precio) {
        return productoService.precioMayorA(precio);
    }
    
    public List<Producto> buscarPorRangoPrecio(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor al máximo");
        }
        return productoService.precioEntre(min, max);
    }
    
    private void validarProducto(Producto producto) {
        if (producto.getId() == null || producto.getId() <= 0) {
            throw new IllegalArgumentException("ID de producto inválido");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (producto.getCategoria() == null || producto.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría del producto es obligatoria");
        }
        if (producto.getPrecio() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
    }
}
