package com.inventario.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GastoForm {
    private String categoria, descripcion, medioPago, comprobante, observaciones;
    private BigDecimal importe;
    private LocalDate fecha = LocalDate.now();
    public String getCategoria(){return categoria;} public void setCategoria(String v){categoria=v;}
    public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
    public BigDecimal getImporte(){return importe;} public void setImporte(BigDecimal v){importe=v;}
    public LocalDate getFecha(){return fecha;} public void setFecha(LocalDate v){fecha=v;}
    public String getMedioPago(){return medioPago;} public void setMedioPago(String v){medioPago=v;}
    public String getComprobante(){return comprobante;} public void setComprobante(String v){comprobante=v;}
    public String getObservaciones(){return observaciones;} public void setObservaciones(String v){observaciones=v;}
}
