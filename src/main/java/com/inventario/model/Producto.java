package com.inventario.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El SKU es obligatorio.")
    @Size(max = 60, message = "El SKU no puede superar los 60 caracteres.")
    @Column(nullable = false, unique = true, length = 60)
    private String sku;

    @Size(max = 80, message = "El código de barras no puede superar los 80 caracteres.")
    @Column(unique = true, length = 80)
    private String codigoBarras;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 180, message = "La descripción no puede superar los 180 caracteres.")
    @Column(nullable = false, length = 180)
    private String descripcion;

    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo.")
    @Digits(integer = 12, fraction = 2, message = "El precio admite hasta 12 enteros y 2 decimales.")
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precio = BigDecimal.ZERO;

    @NotNull(message = "El costo es obligatorio.")
    @DecimalMin(value = "0.00", message = "El costo no puede ser negativo.")
    @Digits(integer = 12, fraction = 2, message = "El costo admite hasta 12 enteros y 2 decimales.")
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal costo = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @Column(nullable = false)
    private boolean activo = true;

    protected Producto() {}

    public Producto(String sku, String codigoBarras, String descripcion,
                    BigDecimal precio, BigDecimal costo) {
        this.sku = sku;
        this.codigoBarras = codigoBarras;
        this.descripcion = descripcion;
        this.precio = precio;
        this.costo = costo;
    }

    public void actualizarDatos(String sku, String codigoBarras, String descripcion,
                                BigDecimal precio, BigDecimal costo,
                                Categoria categoria, Proveedor proveedor) {
        this.sku = sku;
        this.codigoBarras = codigoBarras;
        this.descripcion = descripcion;
        this.precio = precio;
        this.costo = costo;
        this.categoria = categoria;
        this.proveedor = proveedor;
    }

    public void actualizarCosto(BigDecimal costo) {
        if (costo == null || costo.signum() < 0) throw new IllegalArgumentException("El costo no puede ser negativo.");
        this.costo = costo;
    }

    public void reactivar() {
        this.activo = true;
    }

    public void desactivar() { this.activo = false; }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getCodigoBarras() { return codigoBarras; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public BigDecimal getCosto() { return costo; }
    public Categoria getCategoria() { return categoria; }
    public Proveedor getProveedor() { return proveedor; }
    public boolean isActivo() { return activo; }
}
