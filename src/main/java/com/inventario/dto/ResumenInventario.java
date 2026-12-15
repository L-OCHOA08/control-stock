package com.inventario.dto;

import java.math.BigDecimal;

public class ResumenInventario {
    private final long productosActivos;
    private final long depositosActivos;
    private final long productosConStockBajo;
    private final long productosSinStock;
    private final BigDecimal valorInventario;

    public ResumenInventario(long productosActivos, long depositosActivos,
            long productosConStockBajo, long productosSinStock, BigDecimal valorInventario) {
        this.productosActivos = productosActivos;
        this.depositosActivos = depositosActivos;
        this.productosConStockBajo = productosConStockBajo;
        this.productosSinStock = productosSinStock;
        this.valorInventario = valorInventario;
    }
    public long getProductosActivos() { return productosActivos; }
    public long getDepositosActivos() { return depositosActivos; }
    public long getProductosConStockBajo() { return productosConStockBajo; }
    public long getProductosSinStock() { return productosSinStock; }
    public BigDecimal getValorInventario() { return valorInventario; }
}
