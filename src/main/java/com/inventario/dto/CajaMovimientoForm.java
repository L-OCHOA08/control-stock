package com.inventario.dto;
import java.math.BigDecimal;
public class CajaMovimientoForm {private String concepto;private BigDecimal importe;private String medio="Efectivo";public String getConcepto(){return concepto;}public void setConcepto(String v){concepto=v;}public BigDecimal getImporte(){return importe;}public void setImporte(BigDecimal v){importe=v;}public String getMedio(){return medio;}public void setMedio(String v){medio=v;}}
