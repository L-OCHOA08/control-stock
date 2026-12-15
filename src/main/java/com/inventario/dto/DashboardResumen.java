package com.inventario.dto;

import java.math.BigDecimal;

public class DashboardResumen {
    private final BigDecimal ventas;
    private final long cantidadVentas;
    private final BigDecimal compras;
    private final long cantidadCompras;
    private final BigDecimal gastos;
    private final long cantidadGastos;
    private final BigDecimal deudaClientes;
    private final BigDecimal deudaProveedores;
    private final BigDecimal resultadoOperativo;
    private final BigDecimal saldoCaja;

    public DashboardResumen(BigDecimal ventas, long cantidadVentas, BigDecimal compras,
            long cantidadCompras, BigDecimal gastos, long cantidadGastos,
            BigDecimal deudaClientes, BigDecimal deudaProveedores,
            BigDecimal resultadoOperativo, BigDecimal saldoCaja) {
        this.ventas=ventas; this.cantidadVentas=cantidadVentas; this.compras=compras;
        this.cantidadCompras=cantidadCompras; this.gastos=gastos; this.cantidadGastos=cantidadGastos;
        this.deudaClientes=deudaClientes; this.deudaProveedores=deudaProveedores;
        this.resultadoOperativo=resultadoOperativo; this.saldoCaja=saldoCaja;
    }
    public BigDecimal getVentas(){return ventas;}
    public long getCantidadVentas(){return cantidadVentas;}
    public BigDecimal getCompras(){return compras;}
    public long getCantidadCompras(){return cantidadCompras;}
    public BigDecimal getGastos(){return gastos;}
    public long getCantidadGastos(){return cantidadGastos;}
    public BigDecimal getDeudaClientes(){return deudaClientes;}
    public BigDecimal getDeudaProveedores(){return deudaProveedores;}
    public BigDecimal getResultadoOperativo(){return resultadoOperativo;}
    public BigDecimal getSaldoCaja(){return saldoCaja;}
}
