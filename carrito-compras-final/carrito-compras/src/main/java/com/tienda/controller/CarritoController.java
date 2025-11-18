package com.tienda.controller;

import com.tienda.model.ItemCarrito;
import com.tienda.usecase.CarritoUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST para la gestión del carrito de compras.
 * 
 * Maneja todas las operaciones relacionadas con el carrito:
 * - Agregar productos al carrito
 * - Ver contenido del carrito
 * - Actualizar cantidades
 * - Eliminar productos del carrito
 * 
 * Endpoints disponibles:
 * - POST /carrito/agregar/{id}?cantidad=X - Agregar producto al carrito
 * - GET /carrito - Ver contenido del carrito
 * - PUT /carrito/cantidad/{id}?cantidad=X - Actualizar cantidad
 * - DELETE /carrito/eliminar/{id} - Eliminar producto del carrito
 */
@RestController
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoUseCase carritoUseCase;

    /**
     * Constructor que inyecta el caso de uso del carrito.
     * 
     * @param carritoUseCase caso de uso que contiene la lógica de negocio del carrito
     */
    public CarritoController(CarritoUseCase carritoUseCase) {
        this.carritoUseCase = carritoUseCase;
    }

    /**
     * Agrega un producto al carrito.
     * 
     * @param id       ID del producto a agregar
     * @param cantidad Cantidad del producto a agregar
     * @return Respuesta HTTP con el resultado de la operación
     */
    /**
     * Endpoint para agregar un producto al carrito.
     * Si el producto ya existe en el carrito, suma la cantidad.
     * 
     * @param id identificador del producto a agregar
     * @param cantidad cantidad del producto (debe ser > 0)
     * @return ResponseEntity con mensaje de éxito o error
     */
    @PostMapping("/agregar/{id}")
    public ResponseEntity<?> agregar(@PathVariable int id, @RequestParam int cantidad) {
        try {
            carritoUseCase.agregarProductoAlCarrito(id, cantidad);
            return ResponseEntity.ok("Producto agregado al carrito");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint para ver el contenido actual del carrito.
     * 
     * @return lista de items en el carrito con sus detalles
     */
    @GetMapping
    public List<ItemCarrito> ver() { 
        return carritoUseCase.verCarrito(); 
    }

    /**
     * Endpoint para actualizar la cantidad de un producto en el carrito.
     * Si la cantidad es 0, elimina el producto del carrito.
     * 
     * @param id identificador del producto a actualizar
     * @param cantidad nueva cantidad (>= 0)
     * @return ResponseEntity con mensaje de éxito o error
     */
    @PutMapping("/cantidad/{id}")
    public ResponseEntity<?> actualizar(@PathVariable int id, @RequestParam int cantidad) {
        try {
            carritoUseCase.actualizarCantidadEnCarrito(id, cantidad);
            return ResponseEntity.ok("Cantidad actualizada");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint para eliminar completamente un producto del carrito.
     * 
     * @param id identificador del producto a eliminar
     * @return ResponseEntity con mensaje de éxito o error
     */
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        try {
            carritoUseCase.eliminarProductoDelCarrito(id);
            return ResponseEntity.ok("Producto eliminado del carrito");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}