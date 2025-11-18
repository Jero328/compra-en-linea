package com.tienda.repository;

import com.tienda.model.ItemCarrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {
    
    @Query("SELECT i FROM ItemCarrito i WHERE i.producto.id = :productoId AND i.pedidoId IS NULL")
    Optional<ItemCarrito> findByProductoId(@Param("productoId") Integer productoId);
    
    @Query("SELECT i FROM ItemCarrito i WHERE i.pedidoId IS NULL")
    List<ItemCarrito> findItemsEnCarrito();
    
    void deleteByProductoId(Integer productoId);
}
