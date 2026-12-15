package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "devoluciones")
public class Devolucion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDevolucion tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id")
    private Venta venta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_id")
    private Compra compra;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "venta_detalle_id")
    private VentaDetalle ventaDetalle;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "compra_detalle_id")
    private CompraDetalle compraDetalle;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidad;

    @Column(length = 500)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoDevolucion estado = EstadoDevolucion.BORRADOR;

    @Column(nullable = false)
    private LocalDateTime creada = LocalDateTime.now();

    private LocalDateTime procesada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    protected Devolucion() {}

    public Devolucion(TipoDevolucion tipo, Venta venta, Compra compra, BigDecimal cantidad, String motivo) {
        this.tipo = tipo;
        this.venta = venta;
        this.compra = compra;
        this.cantidad = cantidad;
        this.motivo = motivo == null || motivo.isBlank() ? null : motivo.trim();
    }

    public Devolucion(TipoDevolucion tipo, Venta venta, Compra compra, VentaDetalle ventaDetalle,
                      CompraDetalle compraDetalle, BigDecimal cantidad, String motivo) {
        this.tipo=tipo; this.venta=venta; this.compra=compra; this.ventaDetalle=ventaDetalle;
        this.compraDetalle=compraDetalle; this.cantidad=cantidad;
        this.motivo=motivo == null || motivo.isBlank() ? null : motivo.trim();
    }

    public void procesar(Usuario usuario) {
        if (estado != EstadoDevolucion.BORRADOR) {
            throw new IllegalStateException("La devolución ya fue procesada.");
        }
        estado = EstadoDevolucion.PROCESADA;
        procesada = LocalDateTime.now();
        this.usuario = usuario;
    }

    public Long getId() { return id; }
    public TipoDevolucion getTipo() { return tipo; }
    public Venta getVenta() { return venta; }
    public Compra getCompra() { return compra; }
    public BigDecimal getCantidad() { return cantidad; }
    public VentaDetalle getVentaDetalle() { return ventaDetalle; }
    public CompraDetalle getCompraDetalle() { return compraDetalle; }
    public String getMotivo() { return motivo; }
    public EstadoDevolucion getEstado() { return estado; }
    public LocalDateTime getCreada() { return creada; }
    public LocalDateTime getProcesada() { return procesada; }
    public Usuario getUsuario() { return usuario; }
    @Transient public Producto getProducto() { return tipo == TipoDevolucion.CLIENTE ? (ventaDetalle != null ? ventaDetalle.getProducto() : venta.getProducto()) : (compraDetalle != null ? compraDetalle.getProducto() : compra.getProducto()); }
    @Transient public Deposito getDeposito() { return tipo == TipoDevolucion.CLIENTE ? venta.getDeposito() : compra.getDeposito(); }
}
