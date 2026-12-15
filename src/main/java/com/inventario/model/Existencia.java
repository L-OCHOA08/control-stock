package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "existencias", uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id","deposito_id"}))
public class Existencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="producto_id") private Producto producto;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="deposito_id") private Deposito deposito;
    @Column(nullable=false, precision=14, scale=3) private BigDecimal cantidad = BigDecimal.ZERO;
    @Column(nullable=false, precision=14, scale=3) private BigDecimal stockMinimo = BigDecimal.ZERO;
    @Version private Long version;

    protected Existencia() {}
    public Existencia(Producto producto, Deposito deposito, BigDecimal cantidadInicial, BigDecimal stockMinimo) {
        this.producto=producto; this.deposito=deposito;
        this.cantidad=cantidadInicial; this.stockMinimo=stockMinimo;
    }
    public void sumar(BigDecimal cantidad){ this.cantidad=this.cantidad.add(cantidad); }
    public void actualizarStockMinimo(BigDecimal valor){ if(valor==null || valor.signum()<0) throw new IllegalArgumentException("El stock mínimo no puede ser negativo."); this.stockMinimo=valor; }
    public void restar(BigDecimal cantidad){
        if (cantidad.signum() <= 0 || this.cantidad.compareTo(cantidad)<0)
            throw new IllegalArgumentException("Stock insuficiente o cantidad inválida.");
        this.cantidad=this.cantidad.subtract(cantidad);
    }
    public Long getId(){return id;} public Producto getProducto(){return producto;}
    public Deposito getDeposito(){return deposito;} public BigDecimal getCantidad(){return cantidad;}
    public BigDecimal getStockMinimo(){return stockMinimo;}
}
