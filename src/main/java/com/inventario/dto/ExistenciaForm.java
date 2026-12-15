package com.inventario.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ExistenciaForm {
    @NotNull(message = "Seleccioná un producto.")
    private Long productoId;
    @NotNull(message = "La cantidad inicial es obligatoria.")
    @DecimalMin(value = "0.000", message = "La cantidad no puede ser negativa.")
    private BigDecimal cantidadInicial;
    @NotNull(message = "El stock mínimo es obligatorio.")
    @DecimalMin(value = "0.000", message = "El stock mínimo no puede ser negativo.")
    private BigDecimal stockMinimo;
    public Long getProductoId(){return productoId;} public void setProductoId(Long v){productoId=v;}
    public BigDecimal getCantidadInicial(){return cantidadInicial;} public void setCantidadInicial(BigDecimal v){cantidadInicial=v;}
    public BigDecimal getStockMinimo(){return stockMinimo;} public void setStockMinimo(BigDecimal v){stockMinimo=v;}
}
