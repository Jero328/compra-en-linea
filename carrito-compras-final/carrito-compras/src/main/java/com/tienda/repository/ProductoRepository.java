package com.tienda.repository;

import com.tienda.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    
    List<Producto> findByCategoriaIgnoreCase(String categoria);
    
    List<Producto> findByPrecioGreaterThan(double precio);
    
    List<Producto> findByPrecioBetween(double min, double max);
    
    @Query("SELECT p FROM Producto p WHERE LOWER(p.categoria) = LOWER(:categoria)")
    List<Producto> buscarPorCategoria(@Param("categoria") String categoria);
}
