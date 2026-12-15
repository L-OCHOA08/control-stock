package com.inventario.dto;

import java.math.BigDecimal;

public class DashboardMes {
    private final String etiqueta;
    private final BigDecimal ventas;
    private final BigDecimal gastos;
    private final int porcentajeVentas;
    private final int porcentajeGastos;

    public DashboardMes(String etiqueta, BigDecimal ventas, BigDecimal gastos,
                        int porcentajeVentas, int porcentajeGastos) {
        this.etiqueta = etiqueta;
        this.ventas = ventas;
        this.gastos = gastos;
        this.porcentajeVentas = porcentajeVentas;
        this.porcentajeGastos = porcentajeGastos;
    }
    public String getEtiqueta() { return etiqueta; }
    public BigDecimal getVentas() { return ventas; }
    public BigDecimal getGastos() { return gastos; }
    public int getPorcentajeVentas() { return porcentajeVentas; }
    public int getPorcentajeGastos() { return porcentajeGastos; }
}
