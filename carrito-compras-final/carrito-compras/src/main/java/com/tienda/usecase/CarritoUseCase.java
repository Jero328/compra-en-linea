package com.tienda.usecase;

import com.tienda.model.ItemCarrito;
import com.tienda.model.Producto;
import com.tienda.service.CarritoService;
import com.tienda.service.ProductoService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CarritoUseCase {
    
    private final CarritoService carritoService;
    private final ProductoService productoService;
    
    public CarritoUseCase(CarritoService carritoService, ProductoService productoService) {
        this.carritoService = carritoService;
        this.productoService = productoService;
    }
    
    public void agregarProductoAlCarrito(int productoId, int cantidad) {
        validarCantidad(cantidad);
        
        Producto producto = productoService.porId(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        
        carritoService.agregar(producto, cantidad);
    }
    
    public List<ItemCarrito> verCarrito() {
        return carritoService.verCarrito();
    }
    
    public void actualizarCantidadEnCarrito(int productoId, int cantidad) {
        validarCantidadParaActualizar(cantidad);
        carritoService.actualizarCantidad(productoId, cantidad);
    }
    
    public void eliminarProductoDelCarrito(int productoId) {
        carritoService.eliminar(productoId);
    }
    
    public double calcularTotalCarrito() {
        return carritoService.totalAntesDescuento();
    }
    
    public boolean carritoEstaVacio() {
        return carritoService.estaVacio();
    }
    
    public void vaciarCarrito() {
        carritoService.vaciar();
    }
    
    public double aplicarDescuento(double total) {
        // Regla de negocio: 5% de descuento si el total es mayor a $100,000
        return total > 100000 ? total * 0.05 : 0;
    }
    
    private void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
    }
    
    private void validarCantidadParaActualizar(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
    }
}
