package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "compras")
public class Compra {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "deposito_id")
    private Deposito deposito;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal costoUnitario;

    @Column(nullable = false, precision = 26, scale = 2)
    private BigDecimal total;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CompraDetalle> detalles = new ArrayList<>();

    @Column(length = 100)
    private String numeroComprobante;

    @Column(length = 500)
    private String observacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCompra estado = EstadoCompra.BORRADOR;

    @Column(nullable = false)
    private LocalDateTime creada = LocalDateTime.now();

    private LocalDateTime recibida;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean aCredito = false;

    private LocalDate fechaVencimiento;

    protected Compra() {}

    public Compra(Proveedor proveedor, Deposito deposito, Producto producto,
                  BigDecimal cantidad, BigDecimal costoUnitario,
                  String numeroComprobante, String observacion) {
        this.proveedor = proveedor;
        this.deposito = deposito;
        this.producto = producto;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.total = cantidad.multiply(costoUnitario).setScale(2, java.math.RoundingMode.HALF_UP);
        this.numeroComprobante = limpiar(numeroComprobante);
        this.observacion = limpiar(observacion);
    }

    public Compra(Proveedor proveedor, Deposito deposito, List<CompraDetalle> detalles,
                  String numeroComprobante, String observacion) {
        if (detalles == null || detalles.isEmpty()) throw new IllegalArgumentException("Agregá al menos un producto a la compra.");
        this.proveedor = proveedor; this.deposito = deposito;
        this.numeroComprobante = limpiar(numeroComprobante); this.observacion = limpiar(observacion);
        for (CompraDetalle detalle : detalles) { detalle.asignarCompra(this); this.detalles.add(detalle); }
        CompraDetalle primero = detalles.get(0);
        this.producto = primero.getProducto(); this.cantidad = primero.getCantidad();
        this.costoUnitario = primero.getCostoUnitario();
        this.total = detalles.stream().map(CompraDetalle::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<CompraDetalle> getDetalles() {
        if (detalles.isEmpty() && producto != null) return List.of(new CompraDetalle(producto, cantidad, costoUnitario));
        return List.copyOf(detalles);
    }

    public void configurarCondicionPago(boolean aCredito, LocalDate fechaVencimiento) {
        if (estado != EstadoCompra.BORRADOR) throw new IllegalStateException("No se puede modificar una compra recibida.");
        if (aCredito && fechaVencimiento == null) throw new IllegalArgumentException("Indicá la fecha de vencimiento de la compra a crédito.");
        this.aCredito = aCredito;
        this.fechaVencimiento = aCredito ? fechaVencimiento : null;
    }

    public void marcarRecibida() {
        if (estado != EstadoCompra.BORRADOR) {
            throw new IllegalStateException("La compra ya fue recibida.");
        }
        estado = EstadoCompra.RECIBIDA;
        recibida = LocalDateTime.now();
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public Long getId() { return id; }
    public Proveedor getProveedor() { return proveedor; }
    public Deposito getDeposito() { return deposito; }
    public Producto getProducto() { return producto; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public BigDecimal getTotal() { return detalles.isEmpty() ? total : detalles.stream().map(CompraDetalle::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public String getNumeroComprobante() { return numeroComprobante; }
    public String getObservacion() { return observacion; }
    public EstadoCompra getEstado() { return estado; }
    public LocalDateTime getCreada() { return creada; }
    public LocalDateTime getRecibida() { return recibida; }
    public boolean isaCredito() { return aCredito; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
}
