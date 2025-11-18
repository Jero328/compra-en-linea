package com.tienda.service;

import com.tienda.model.Producto;
import com.tienda.repository.ProductoRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Servicio de infraestructura para la gestión de productos.
 * 
 * Esta clase forma parte de la capa de servicio en la arquitectura hexagonal
 * y se encarga de la persistencia y operaciones de base de datos relacionadas
 * con los productos.
 * 
 * Responsabilidades:
 * - Interactuar con el repositorio de productos
 * - Inicializar datos de prueba al arrancar la aplicación
 * - Proporcionar operaciones CRUD básicas
 * - Ejecutar consultas específicas de productos
 */
@Service
public class ProductoService {
    
    private final ProductoRepository productoRepository;

    /**
     * Constructor que inyecta el repositorio de productos.
     * 
     * @param productoRepository repositorio JPA para operaciones de base de datos
     */
    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }
    
    /**
     * Método ejecutado automáticamente después de la construcción del bean.
     * Inicializa la base de datos con productos de prueba si está vacía.
     * 
     * Los productos iniciales son:
     * - Celular ($800,000) - Categoría: Electrónica
     * - Camiseta ($50,000) - Categoría: Ropa  
     * - Silla ($120,000) - Categoría: Hogar
     */
    @PostConstruct
    public void inicializarDatos() {
        if (productoRepository.count() == 0) {
            productoRepository.save(new Producto(1, "Celular", "Electrónica", 800000));
            productoRepository.save(new Producto(2, "Camiseta", "Ropa", 50000));
            productoRepository.save(new Producto(3, "Silla", "Hogar", 120000));
        }
    }

    public List<Producto> listar() { 
        return productoRepository.findAll(); 
    }

    public Optional<Producto> porId(int id) { 
        return productoRepository.findById(id); 
    }

    public boolean existeId(int id) { 
        return productoRepository.existsById(id); 
    }

    public Producto crear(Producto p) { 
        return productoRepository.save(p); 
    }

    public Producto actualizar(int id, Producto p) { 
        return productoRepository.save(p); 
    }

    public void eliminar(int id) { 
        productoRepository.deleteById(id); 
    }

    public List<Producto> porCategoria(String categoria) {
        return productoRepository.findByCategoriaIgnoreCase(categoria);
    }

    public List<Producto> precioMayorA(double minimo) {
        return productoRepository.findByPrecioGreaterThan(minimo);
    }

    public List<Producto> precioEntre(double min, double max) {
        return productoRepository.findByPrecioBetween(min, max);
    }
}