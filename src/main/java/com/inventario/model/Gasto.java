package com.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "gastos", indexes = {
    @Index(name = "idx_gastos_fecha", columnList = "fecha"),
    @Index(name = "idx_gastos_categoria", columnList = "categoria")
})
public class Gasto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60) private String categoria;
    @Column(nullable = false, length = 180) private String descripcion;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal importe;
    @Column(nullable = false) private LocalDate fecha;
    @Column(nullable = false, length = 30) private String medioPago;
    @Column(length = 100) private String comprobante;
    @Column(length = 500) private String observaciones;

    protected Gasto() {}
    public Gasto(String categoria, String descripcion, BigDecimal importe, LocalDate fecha,
                 String medioPago, String comprobante, String observaciones) {
        this.categoria=categoria.trim(); this.descripcion=descripcion.trim(); this.importe=importe;
        this.fecha=fecha; this.medioPago=medioPago.trim();
        this.comprobante=limpiar(comprobante); this.observaciones=limpiar(observaciones);
    }
    private String limpiar(String v) { return v==null || v.isBlank() ? null : v.trim(); }
    public Long getId(){return id;} public String getCategoria(){return categoria;}
    public String getDescripcion(){return descripcion;} public BigDecimal getImporte(){return importe;}
    public LocalDate getFecha(){return fecha;} public String getMedioPago(){return medioPago;}
    public String getComprobante(){return comprobante;} public String getObservaciones(){return observaciones;}
}
