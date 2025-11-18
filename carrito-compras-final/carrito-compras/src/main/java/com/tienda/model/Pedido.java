package com.tienda.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(nullable = false)
    private LocalDateTime fechaHora;
    
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private List<ItemCarrito> items;
    
    @Column(nullable = false)
    private double totalAntesDescuento;
    
    @Column(nullable = false)
    private double descuentoAplicado;
    
    @Column(nullable = false)
    private double totalFinal;

    public Pedido() { }

    public Pedido(int id, LocalDateTime fechaHora, List<ItemCarrito> items,
                  double totalAntesDescuento, double descuentoAplicado, double totalFinal) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.items = items;
        this.totalAntesDescuento = totalAntesDescuento;
        this.descuentoAplicado = descuentoAplicado;
        this.totalFinal = totalFinal;
    }

    public int getId() { return id; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public List<ItemCarrito> getItems() { return items; }
    public double getTotalAntesDescuento() { return totalAntesDescuento; }
    public double getDescuentoAplicado() { return descuentoAplicado; }
    public double getTotalFinal() { return totalFinal; }

    public void setId(int id) { this.id = id; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public void setItems(List<ItemCarrito> items) { this.items = items; }
    public void setTotalAntesDescuento(double totalAntesDescuento) { this.totalAntesDescuento = totalAntesDescuento; }
    public void setDescuentoAplicado(double descuentoAplicado) { this.descuentoAplicado = descuentoAplicado; }
    public void setTotalFinal(double totalFinal) { this.totalFinal = totalFinal; }

    @Override
    public String toString() {
        return "Pedido{" +
                "id=" + id +
                ", fechaHora=" + fechaHora +
                ", totalAntesDescuento=" + totalAntesDescuento +
                ", descuentoAplicado=" + descuentoAplicado +
                ", totalFinal=" + totalFinal +
                '}';
    }
}