package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cuentas_pagar_movimientos")
public class CuentaPagarMovimiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_id")
    private Compra compra;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoCuentaMovimiento tipo;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal importe;
    @Column(length = 180)
    private String concepto;
    @Column(length = 30)
    private String medioPago;
    @Column(length = 100)
    private String referencia;
    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    protected CuentaPagarMovimiento() {}
    public CuentaPagarMovimiento(Proveedor proveedor, Compra compra, TipoCuentaMovimiento tipo,
            BigDecimal importe, String concepto, String medioPago, String referencia) {
        this.proveedor=proveedor; this.compra=compra; this.tipo=tipo; this.importe=importe;
        this.concepto=concepto; this.medioPago=medioPago; this.referencia=referencia;
    }
    public Long getId(){return id;} public Proveedor getProveedor(){return proveedor;}
    public Compra getCompra(){return compra;} public TipoCuentaMovimiento getTipo(){return tipo;}
    public BigDecimal getImporte(){return importe;} public String getConcepto(){return concepto;}
    public String getMedioPago(){return medioPago;} public String getReferencia(){return referencia;}
    public LocalDateTime getFecha(){return fecha;}
}
