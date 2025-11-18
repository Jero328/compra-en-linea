package com.tienda.controller;

import com.tienda.model.Producto;
import com.tienda.usecase.ProductoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de productos.
 * 
 * Expone endpoints para el CRUD completo de productos y consultas específicas.
 * Forma parte de la capa de presentación en la arquitectura hexagonal.
 * 
 * Endpoints disponibles:
 * - GET /productos - Listar todos los productos
 * - POST /productos - Crear nuevo producto
 * - GET /productos/{id} - Consultar producto por ID
 * - PUT /productos/{id} - Actualizar producto
 * - DELETE /productos/{id} - Eliminar producto
 * - GET /productos/categoria/{categoria} - Productos por categoría
 * - GET /productos/precio/mayor/{precio} - Productos con precio mayor a X
 * - GET /productos/precio/rango - Productos en rango de precio
 */
@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoUseCase productoUseCase;

    /**
     * Constructor que inyecta el caso de uso de productos.
     * 
     * @param productoUseCase caso de uso que contiene la lógica de negocio
     */
    public ProductoController(ProductoUseCase productoUseCase) {
        this.productoUseCase = productoUseCase;
    }

    /**
     * Endpoint para listar todos los productos del catálogo.
     * 
     * @return lista de todos los productos disponibles
     */
    @GetMapping
    public List<Producto> listar() { 
        return productoUseCase.obtenerCatalogo(); 
    }

    /**
     * Endpoint para crear un nuevo producto.
     * 
     * @param p producto a crear (validado con @Valid)
     * @return ResponseEntity con el producto creado o mensaje de error
     */
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Producto p) {
        try {
            Producto creado = productoUseCase.crearProducto(p);
            return ResponseEntity.ok(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint para consultar un producto específico por su ID.
     * 
     * @param id identificador del producto
     * @return ResponseEntity con el producto encontrado o 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> porId(@PathVariable int id) {
        return productoUseCase.buscarProductoPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Endpoint para actualizar un producto existente.
     * 
     * @param id identificador del producto a actualizar
     * @param p datos actualizados del producto (validados con @Valid)
     * @return ResponseEntity con el producto actualizado o mensaje de error
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable int id, @Valid @RequestBody Producto p) {
        try {
            p.setId(id);
            Producto actualizado = productoUseCase.actualizarProducto(id, p);
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint para eliminar un producto del catálogo.
     * 
     * @param id identificador del producto a eliminar
     * @return ResponseEntity con status 204 (No Content) o mensaje de error
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        try {
            productoUseCase.eliminarProducto(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint para buscar productos por categoría.
     * La búsqueda es insensible a mayúsculas y minúsculas.
     * 
     * @param categoria categoría a buscar (ej: "Electrónica", "Ropa")
     * @return lista de productos de la categoría especificada
     */
    @GetMapping("/categoria/{categoria}")
    public List<Producto> porCategoria(@PathVariable String categoria) {
        return productoUseCase.buscarPorCategoria(categoria);
    }

    /**
     * Endpoint para buscar productos con precio mayor al especificado.
     * 
     * @param min precio mínimo (exclusivo)
     * @return lista de productos con precio mayor a min
     */
    @GetMapping("/precio/mayor/{min}")
    public List<Producto> precioMayorA(@PathVariable double min) {
        return productoUseCase.buscarPorPrecioMayorA(min);
    }

    /**
     * Endpoint para buscar productos en un rango de precios.
     * 
     * @param min precio mínimo (inclusivo)
     * @param max precio máximo (inclusivo)
     * @return lista de productos en el rango especificado
     */
    @GetMapping("/precio/rango")
    public List<Producto> precioEntre(@RequestParam double min, @RequestParam double max) {
        try {
            return productoUseCase.buscarPorRangoPrecio(min, max);
        } catch (IllegalArgumentException e) {
            return List.of(); // Retorna lista vacía si hay error en parámetros
        }
    }
}