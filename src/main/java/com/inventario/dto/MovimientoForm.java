package com.inventario.dto;

import com.inventario.model.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class MovimientoForm {

    @NotNull(message = "Seleccioná un producto.")
    private Long productoId;

    @NotNull(message = "Seleccioná un depósito.")
    private Long depositoId;

    @NotNull(message = "Seleccioná el tipo de movimiento.")
    private TipoMovimiento tipo;

    @NotNull(message = "La cantidad es obligatoria.")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero.")
    @Digits(integer = 11, fraction = 3, message = "La cantidad admite hasta 11 enteros y 3 decimales.")
    private BigDecimal cantidad;

    @Size(max = 500, message = "La observación no puede superar los 500 caracteres.")
    private String observacion;

    @Size(max = 100, message = "La referencia no puede superar los 100 caracteres.")
    private String referencia;

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public Long getDepositoId() { return depositoId; }
    public void setDepositoId(Long depositoId) { this.depositoId = depositoId; }
    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
}
