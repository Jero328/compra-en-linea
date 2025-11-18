package com.tienda.service;

import com.tienda.model.ItemCarrito;
import com.tienda.model.Pedido;
import com.tienda.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PedidoService {
    
    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public Pedido cerrar(List<ItemCarrito> items, double totalAntes) {
        if (items.isEmpty()) throw new IllegalStateException("No se puede cerrar un pedido con carrito vacío");
        double descuento = totalAntes > 100000 ? totalAntes * 0.05 : 0;
        double totalFinal = totalAntes - descuento;

        Pedido pedido = new Pedido();
        pedido.setFechaHora(LocalDateTime.now());
        pedido.setItems(items);
        pedido.setTotalAntesDescuento(totalAntes);
        pedido.setDescuentoAplicado(descuento);
        pedido.setTotalFinal(totalFinal);
        
        return pedidoRepository.save(pedido);
    }
    
    public Pedido cerrar(List<ItemCarrito> items, double totalAntes, double descuento, double totalFinal) {
        if (items.isEmpty()) throw new IllegalStateException("No se puede cerrar un pedido con carrito vacío");
        
        Pedido pedido = new Pedido();
        pedido.setFechaHora(LocalDateTime.now());
        pedido.setItems(items);
        pedido.setTotalAntesDescuento(totalAntes);
        pedido.setDescuentoAplicado(descuento);
        pedido.setTotalFinal(totalFinal);
        
        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        
        // Asignar los items al pedido
        for (ItemCarrito item : items) {
            item.setPedidoId(pedidoGuardado.getId());
        }
        
        return pedidoGuardado;
    }

    public List<Pedido> historial() { 
        return pedidoRepository.findAllOrderByFechaHoraDesc(); 
    }
}