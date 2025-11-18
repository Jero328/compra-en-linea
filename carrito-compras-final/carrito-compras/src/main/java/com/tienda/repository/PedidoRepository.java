package com.tienda.repository;

import com.tienda.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    
    @Query("SELECT p FROM Pedido p ORDER BY p.fechaHora DESC")
    List<Pedido> findAllOrderByFechaHoraDesc();
}
