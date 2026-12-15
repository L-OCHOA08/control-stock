package com.inventario.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class FilaImportacionInventario implements Serializable {
    private int numeroFila;
    private String sku, codigoBarras, descripcion, categoria, proveedor, error;
    private BigDecimal precio, costo, cantidad, stockMinimo;
    public int getNumeroFila(){return numeroFila;} public void setNumeroFila(int v){numeroFila=v;}
    public String getSku(){return sku;} public void setSku(String v){sku=v;}
    public String getCodigoBarras(){return codigoBarras;} public void setCodigoBarras(String v){codigoBarras=v;}
    public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
    public String getCategoria(){return categoria;} public void setCategoria(String v){categoria=v;}
    public String getProveedor(){return proveedor;} public void setProveedor(String v){proveedor=v;}
    public String getError(){return error;} public void setError(String v){error=v;}
    public BigDecimal getPrecio(){return precio;} public void setPrecio(BigDecimal v){precio=v;}
    public BigDecimal getCosto(){return costo;} public void setCosto(BigDecimal v){costo=v;}
    public BigDecimal getCantidad(){return cantidad;} public void setCantidad(BigDecimal v){cantidad=v;}
    public BigDecimal getStockMinimo(){return stockMinimo;} public void setStockMinimo(BigDecimal v){stockMinimo=v;}
}
