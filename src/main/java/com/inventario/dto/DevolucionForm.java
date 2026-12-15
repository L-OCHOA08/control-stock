package com.inventario.dto;

import com.inventario.model.TipoDevolucion;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class DevolucionForm {
    @NotNull(message = "Seleccioná el tipo de devolución.")
    private TipoDevolucion tipo;

    @NotNull(message = "Seleccioná la operación de origen.")
    private Long operacionId;

    private Long detalleId;

    @NotNull(message = "Ingresá la cantidad.")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero.")
    @Digits(integer = 11, fraction = 3, message = "La cantidad admite hasta 3 decimales.")
    private BigDecimal cantidad;

    @Size(max = 500, message = "El motivo no puede superar los 500 caracteres.")
    private String motivo;

    public TipoDevolucion getTipo() { return tipo; }
    public void setTipo(TipoDevolucion tipo) { this.tipo = tipo; }
    public Long getOperacionId() { return operacionId; }
    public void setOperacionId(Long operacionId) { this.operacionId = operacionId; }
    public Long getDetalleId() { return detalleId; }
    public void setDetalleId(Long detalleId) { this.detalleId = detalleId; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
