package com.inventario.dto;
import com.inventario.model.Compra;
import java.math.BigDecimal;
public record CompraPendienteResumen(Compra compra, BigDecimal saldo) {}
