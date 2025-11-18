package com.tienda.service;

import com.tienda.model.ItemCarrito;
import com.tienda.model.Producto;
import com.tienda.repository.ItemCarritoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class CarritoService {
    
    private final ItemCarritoRepository itemCarritoRepository;

    public CarritoService(ItemCarritoRepository itemCarritoRepository) {
        this.itemCarritoRepository = itemCarritoRepository;
    }

    public List<ItemCarrito> verCarrito() {
        return itemCarritoRepository.findItemsEnCarrito();
    }

    public void agregar(Producto p, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser > 0");
        
        Optional<ItemCarrito> existente = itemCarritoRepository.findByProductoId(p.getId());
        if (existente.isPresent()) {
            ItemCarrito item = existente.get();
            item.setCantidad(item.getCantidad() + cantidad);
            itemCarritoRepository.save(item);
        } else {
            ItemCarrito nuevoItem = new ItemCarrito(p, cantidad);
            itemCarritoRepository.save(nuevoItem);
        }
    }

    public void actualizarCantidad(int productoId, int cantidad) {
        Optional<ItemCarrito> itemOpt = itemCarritoRepository.findByProductoId(productoId);
        if (itemOpt.isEmpty()) {
            throw new NoSuchElementException("Producto no está en el carrito");
        }
        
        if (cantidad < 0) throw new IllegalArgumentException("Cantidad no puede ser negativa");
        
        if (cantidad == 0) {
            itemCarritoRepository.deleteByProductoId(productoId);
        } else {
            ItemCarrito item = itemOpt.get();
            item.setCantidad(cantidad);
            itemCarritoRepository.save(item);
        }
    }

    public void eliminar(int productoId) {
        itemCarritoRepository.deleteByProductoId(productoId);
    }

    public double totalAntesDescuento() {
        return verCarrito().stream().mapToDouble(ItemCarrito::getSubtotal).sum();
    }

    public void vaciar() {
        List<ItemCarrito> itemsCarrito = itemCarritoRepository.findItemsEnCarrito();
        itemCarritoRepository.deleteAll(itemsCarrito);
    }

    public boolean estaVacio() {
        return itemCarritoRepository.findItemsEnCarrito().isEmpty();
    }
}