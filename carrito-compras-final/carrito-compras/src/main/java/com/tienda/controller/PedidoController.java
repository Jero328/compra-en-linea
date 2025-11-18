package com.tienda.controller;

import com.tienda.model.Pedido;
import com.tienda.usecase.PedidoUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoUseCase pedidoUseCase;

    public PedidoController(PedidoUseCase pedidoUseCase) {
        this.pedidoUseCase = pedidoUseCase;
    }

    @PostMapping("/cerrar")
    public ResponseEntity<?> cerrar() {
        try {
            Pedido pedido = pedidoUseCase.cerrarPedido();
            return ResponseEntity.ok(pedido);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelar() {
        try {
            pedidoUseCase.cancelarPedido();
            return ResponseEntity.ok("Pedido cancelado; carrito vaciado");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/historial")
    public List<Pedido> historial() {
        return pedidoUseCase.obtenerHistorialPedidos();
    }
}