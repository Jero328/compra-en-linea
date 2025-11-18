package com.tienda.usecase;

import com.tienda.model.ItemCarrito;
import com.tienda.model.Pedido;
import com.tienda.service.PedidoService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoUseCase {
    
    private final PedidoService pedidoService;
    private final CarritoUseCase carritoUseCase;
    
    public PedidoUseCase(PedidoService pedidoService, CarritoUseCase carritoUseCase) {
        this.pedidoService = pedidoService;
        this.carritoUseCase = carritoUseCase;
    }
    
    public Pedido cerrarPedido() {
        if (carritoUseCase.carritoEstaVacio()) {
            throw new IllegalStateException("No se puede cerrar un pedido con carrito vacío");
        }
        
        List<ItemCarrito> items = carritoUseCase.verCarrito();
        double totalAntes = carritoUseCase.calcularTotalCarrito();
        double descuento = carritoUseCase.aplicarDescuento(totalAntes);
        double totalFinal = totalAntes - descuento;
        
        Pedido pedido = pedidoService.cerrar(items, totalAntes, descuento, totalFinal);
        carritoUseCase.vaciarCarrito();
        
        return pedido;
    }
    
    public void cancelarPedido() {
        if (carritoUseCase.carritoEstaVacio()) {
            throw new IllegalStateException("No hay pedido en curso para cancelar");
        }
        carritoUseCase.vaciarCarrito();
    }
    
    public List<Pedido> obtenerHistorialPedidos() {
        return pedidoService.historial();
    }
    
    public double calcularDescuentoAplicable(double total) {
        return carritoUseCase.aplicarDescuento(total);
    }
}
