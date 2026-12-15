package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "compras_detalles")
public class CompraDetalle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "compra_id", nullable = false) private Compra compra;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "producto_id", nullable = false) private Producto producto;
    @Column(nullable = false, precision = 14, scale = 3) private BigDecimal cantidad;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal costoUnitario;
    @Column(nullable = false, precision = 26, scale = 2) private BigDecimal subtotal;
    protected CompraDetalle() {}
    public CompraDetalle(Producto producto, BigDecimal cantidad, BigDecimal costoUnitario) {
        this.producto=producto; this.cantidad=cantidad; this.costoUnitario=costoUnitario;
        this.subtotal=cantidad.multiply(costoUnitario).setScale(2, RoundingMode.HALF_UP);
    }
    void asignarCompra(Compra compra) { this.compra=compra; }
    public Long getId(){return id;} public Compra getCompra(){return compra;} public Producto getProducto(){return producto;}
    public BigDecimal getCantidad(){return cantidad;} public BigDecimal getCostoUnitario(){return costoUnitario;}
    public BigDecimal getSubtotal(){return subtotal;}
}
