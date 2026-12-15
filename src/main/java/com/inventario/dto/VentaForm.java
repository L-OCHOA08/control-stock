package com.inventario.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;
public class VentaForm {
 @NotNull(message="Seleccioná un depósito.") private Long depositoId;
 private Long clienteId;
 @NotEmpty(message="Agregá al menos un producto.") @Size(max=30,message="Una venta admite hasta 30 productos distintos.") @Valid private List<VentaItemForm> items = new ArrayList<>(List.of(new VentaItemForm()));
 @Size(max=100,message="El comprobante no puede superar los 100 caracteres.") private String numeroComprobante;
 @Size(max=500,message="La observación no puede superar los 500 caracteres.") private String observacion;
 public Long getDepositoId(){return depositoId;} public void setDepositoId(Long v){depositoId=v;} public Long getClienteId(){return clienteId;} public void setClienteId(Long v){clienteId=v;}
 public List<VentaItemForm> getItems(){return items;} public void setItems(List<VentaItemForm> v){items=v;}
 public String getNumeroComprobante(){return numeroComprobante;} public void setNumeroComprobante(String v){numeroComprobante=v;}
 public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;}
}
