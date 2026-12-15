package com.inventario.dto;
import com.inventario.model.Proveedor;
import java.math.BigDecimal;
public record ProveedorCuentaResumen(Proveedor proveedor, BigDecimal saldo) {}
