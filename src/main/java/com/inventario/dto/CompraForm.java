package com.inventario.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
public class CompraForm {
 @NotNull(message="Seleccioná un proveedor.") private Long proveedorId;
 @NotNull(message="Seleccioná un depósito.") private Long depositoId;
 @NotEmpty(message="Agregá al menos un producto.") @Size(max=30,message="Una compra admite hasta 30 productos distintos.") @Valid private List<CompraItemForm> items = new ArrayList<>(List.of(new CompraItemForm()));
 @Size(max=100,message="El comprobante no puede superar los 100 caracteres.") private String numeroComprobante;
 @Size(max=500,message="La observación no puede superar los 500 caracteres.") private String observacion;
 private boolean aCredito;
 private LocalDate fechaVencimiento;
 public Long getProveedorId(){return proveedorId;} public void setProveedorId(Long v){proveedorId=v;}
 public Long getDepositoId(){return depositoId;} public void setDepositoId(Long v){depositoId=v;}
 public List<CompraItemForm> getItems(){return items;} public void setItems(List<CompraItemForm> v){items=v;}
 public String getNumeroComprobante(){return numeroComprobante;} public void setNumeroComprobante(String v){numeroComprobante=v;}
 public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;}
 public boolean isaCredito(){return aCredito;} public void setaCredito(boolean v){aCredito=v;}
 public LocalDate getFechaVencimiento(){return fechaVencimiento;} public void setFechaVencimiento(LocalDate v){fechaVencimiento=v;}
}
