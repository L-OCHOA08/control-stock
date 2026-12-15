package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="transferencia_detalles")
public class TransferenciaDetalle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="transferencia_id") private Transferencia transferencia;
    @ManyToOne(optional=false) @JoinColumn(name="producto_id") private Producto producto;
    @Column(nullable=false, precision=14, scale=3) private BigDecimal cantidad;
    protected TransferenciaDetalle() {}
    public TransferenciaDetalle(Producto producto, BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0) throw new IllegalArgumentException("Cantidad inválida.");
        this.producto=producto; this.cantidad=cantidad;
    }
    void asociar(Transferencia t){this.transferencia=t;}
    public Producto getProducto(){return producto;} public BigDecimal getCantidad(){return cantidad;}
}
