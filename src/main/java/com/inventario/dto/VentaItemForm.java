package com.inventario.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class VentaItemForm {
 @NotNull(message="Seleccioná un producto.") private Long productoId;
 @NotNull(message="Ingresá la cantidad.") @DecimalMin(value="0.001",message="La cantidad debe ser mayor que cero.") @Digits(integer=11,fraction=3,message="La cantidad admite hasta 3 decimales.") private BigDecimal cantidad;
 public Long getProductoId(){return productoId;} public void setProductoId(Long v){productoId=v;}
 public BigDecimal getCantidad(){return cantidad;} public void setCantidad(BigDecimal v){cantidad=v;}
}
