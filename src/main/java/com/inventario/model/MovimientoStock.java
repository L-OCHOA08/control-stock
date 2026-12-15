package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_stock", indexes = @Index(columnList = "fecha"))
public class MovimientoStock {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="producto_id") private Producto producto;
    @ManyToOne(optional=false) @JoinColumn(name="deposito_id") private Deposito deposito;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=40) private TipoMovimiento tipo;
    @Column(nullable=false, precision=14, scale=3) private BigDecimal cantidad;
    @Column(nullable=false, precision=14, scale=3) private BigDecimal existenciaResultante;
    @Column(nullable=false) private LocalDateTime fecha;
    @Column(length=500) private String observacion;
    @Column(length=100) private String referencia;
    @ManyToOne @JoinColumn(name="usuario_id") private Usuario usuario;

    protected MovimientoStock() {}
    public MovimientoStock(Producto p, Deposito d, TipoMovimiento t, BigDecimal c,
                           BigDecimal resultado, String observacion, String referencia, Usuario usuario) {
        this.producto=p; this.deposito=d; this.tipo=t; this.cantidad=c;
        this.existenciaResultante=resultado; this.observacion=observacion;
        this.referencia=referencia; this.usuario=usuario; this.fecha=LocalDateTime.now();
    }
    public Long getId(){return id;} public Producto getProducto(){return producto;}
    public Deposito getDeposito(){return deposito;} public TipoMovimiento getTipo(){return tipo;}
    public BigDecimal getCantidad(){return cantidad;} public BigDecimal getExistenciaResultante(){return existenciaResultante;}
    public LocalDateTime getFecha(){return fecha;} public String getObservacion(){return observacion;}
    public String getReferencia(){return referencia;} public Usuario getUsuario(){return usuario;}
}
