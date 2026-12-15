package com.inventario.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public class TransferenciaForm {
    @NotNull(message = "Seleccioná el depósito de origen.")
    private Long origenId;

    @NotNull(message = "Seleccioná el depósito de destino.")
    private Long destinoId;

    @NotNull(message = "Seleccioná un producto.")
    private Long productoId;

    @NotNull(message = "Ingresá la cantidad.")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero.")
    @Digits(integer = 11, fraction = 3, message = "La cantidad admite hasta 3 decimales.")
    private BigDecimal cantidad;

    public Long getOrigenId() { return origenId; }
    public void setOrigenId(Long origenId) { this.origenId = origenId; }
    public Long getDestinoId() { return destinoId; }
    public void setDestinoId(Long destinoId) { this.destinoId = destinoId; }
    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
}
