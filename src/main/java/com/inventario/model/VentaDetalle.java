package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "ventas_detalles")
public class VentaDetalle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "venta_id", nullable = false) private Venta venta;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "producto_id", nullable = false) private Producto producto;
    @Column(nullable = false, precision = 14, scale = 3) private BigDecimal cantidad;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal precioUnitario;
    @Column(nullable = false, precision = 26, scale = 2) private BigDecimal subtotal;
    protected VentaDetalle() {}
    public VentaDetalle(Producto producto, BigDecimal cantidad, BigDecimal precioUnitario) {
        this.producto=producto; this.cantidad=cantidad; this.precioUnitario=precioUnitario;
        this.subtotal=cantidad.multiply(precioUnitario).setScale(2, RoundingMode.HALF_UP);
    }
    void asignarVenta(Venta venta) { this.venta=venta; }
    public Long getId(){return id;} public Venta getVenta(){return venta;} public Producto getProducto(){return producto;}
    public BigDecimal getCantidad(){return cantidad;} public BigDecimal getPrecioUnitario(){return precioUnitario;}
    public BigDecimal getSubtotal(){return subtotal;}
}
