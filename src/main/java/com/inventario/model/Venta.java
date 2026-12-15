package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
public class Venta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "deposito_id")
    private Deposito deposito;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 26, scale = 2)
    private BigDecimal total;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<VentaDetalle> detalles = new ArrayList<>();

    @Column(length = 100)
    private String numeroComprobante;

    @Column(length = 500)
    private String observacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVenta estado = EstadoVenta.BORRADOR;

    @Column(nullable = false)
    private LocalDateTime creada = LocalDateTime.now();

    private LocalDateTime confirmada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario vendedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    protected Venta() {}

    public Venta(Deposito deposito, Producto producto, BigDecimal cantidad,
                 BigDecimal precioUnitario, String numeroComprobante, String observacion) {
        this.deposito = deposito;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.total = cantidad.multiply(precioUnitario).setScale(2, RoundingMode.HALF_UP);
        this.numeroComprobante = limpiar(numeroComprobante);
        this.observacion = limpiar(observacion);
    }

    public Venta(Deposito deposito, List<VentaDetalle> detalles, String numeroComprobante, String observacion) {
        if (detalles == null || detalles.isEmpty()) throw new IllegalArgumentException("Agregá al menos un producto a la venta.");
        this.deposito=deposito; this.numeroComprobante=limpiar(numeroComprobante); this.observacion=limpiar(observacion);
        for (VentaDetalle detalle : detalles) { detalle.asignarVenta(this); this.detalles.add(detalle); }
        VentaDetalle primero=detalles.get(0); this.producto=primero.getProducto(); this.cantidad=primero.getCantidad();
        this.precioUnitario=primero.getPrecioUnitario();
        this.total=detalles.stream().map(VentaDetalle::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<VentaDetalle> getDetalles() {
        if (detalles.isEmpty() && producto != null) return List.of(new VentaDetalle(producto, cantidad, precioUnitario));
        return List.copyOf(detalles);
    }

    public void asignarCliente(Cliente cliente) { this.cliente = cliente; }

    public void confirmar(Usuario vendedor) {
        if (estado != EstadoVenta.BORRADOR) {
            throw new IllegalStateException("La venta ya fue confirmada.");
        }
        this.estado = EstadoVenta.CONFIRMADA;
        this.confirmada = LocalDateTime.now();
        this.vendedor = vendedor;
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public Long getId() { return id; }
    public Deposito getDeposito() { return deposito; }
    public Producto getProducto() { return producto; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getTotal() { return detalles.isEmpty() ? total : detalles.stream().map(VentaDetalle::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public String getNumeroComprobante() { return numeroComprobante; }
    public String getObservacion() { return observacion; }
    public EstadoVenta getEstado() { return estado; }
    public LocalDateTime getCreada() { return creada; }
    public LocalDateTime getConfirmada() { return confirmada; }
    public Usuario getVendedor() { return vendedor; }
    public Cliente getCliente() { return cliente; }
}
