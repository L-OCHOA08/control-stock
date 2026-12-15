package com.inventario.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductoForm {

    @NotBlank(message = "El SKU es obligatorio.")
    @Size(max = 60, message = "El SKU no puede superar los 60 caracteres.")
    private String sku;

    @Size(max = 80, message = "El código de barras no puede superar los 80 caracteres.")
    private String codigoBarras;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 180, message = "La descripción no puede superar los 180 caracteres.")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo.")
    @Digits(integer = 12, fraction = 2, message = "El precio admite hasta 2 decimales.")
    private BigDecimal precio;

    @NotNull(message = "El costo es obligatorio.")
    @DecimalMin(value = "0.00", message = "El costo no puede ser negativo.")
    @Digits(integer = 12, fraction = 2, message = "El costo admite hasta 2 decimales.")
    private BigDecimal costo;

    private Long categoriaId;
    private Long proveedorId;

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public Long getProveedorId() { return proveedorId; }
    public void setProveedorId(Long proveedorId) { this.proveedorId = proveedorId; }
}
