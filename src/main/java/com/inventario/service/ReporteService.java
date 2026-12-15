package com.inventario.service;

import com.inventario.dto.ResumenInventario;
import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ReporteService {
    private final ExistenciaRepository existencias;
    private final MovimientoStockRepository movimientos;
    private final ProductoRepository productos;
    private final DepositoRepository depositos;

    public ReporteService(ExistenciaRepository existencias, MovimientoStockRepository movimientos,
            ProductoRepository productos, DepositoRepository depositos) {
        this.existencias = existencias;
        this.movimientos = movimientos;
        this.productos = productos;
        this.depositos = depositos;
    }

    @Transactional(readOnly = true)
    public List<Existencia> listarInventario(Long depositoId, String estado) {
        return existencias.listarInventarioActivo().stream()
                .filter(e -> depositoId == null || e.getDeposito().getId().equals(depositoId))
                .filter(e -> {
                    String filtro = estado == null ? "TODOS" : estado.toUpperCase(Locale.ROOT);
                    boolean sinStock = e.getCantidad().compareTo(BigDecimal.ZERO) <= 0;
                    boolean bajo = e.getCantidad().compareTo(e.getStockMinimo()) <= 0;
                    return switch (filtro) {
                        case "BAJO" -> bajo && !sinStock;
                        case "SIN_STOCK" -> sinStock;
                        default -> true;
                    };
                }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Existencia> listarAlertas() {
        return existencias.listarInventarioActivo().stream()
                .filter(e -> e.getCantidad().compareTo(e.getStockMinimo()) <= 0)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularValorInventario(List<Existencia> filas) {
        return filas.stream()
                .map(e -> e.getProducto().getCosto().multiply(e.getCantidad()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> buscarMovimientos(Long productoId, Long depositoId,
            TipoMovimiento tipo, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? null : hasta.atTime(LocalTime.MAX);
        return movimientos.buscarConFiltros(productoId, depositoId, tipo, inicio, fin);
    }

    @Transactional(readOnly = true)
    public ResumenInventario obtenerResumen() {
        List<Existencia> filas = existencias.listarInventarioActivo();
        long bajo = filas.stream().filter(e -> e.getCantidad().compareTo(e.getStockMinimo()) <= 0
                && e.getCantidad().compareTo(BigDecimal.ZERO) > 0).count();
        long sinStock = filas.stream().filter(e -> e.getCantidad().compareTo(BigDecimal.ZERO) <= 0).count();
        BigDecimal valor = calcularValorInventario(filas);
        return new ResumenInventario(productos.countByActivoTrue(), depositos.countByActivoTrue(),
                bajo, sinStock, valor);
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> ultimosMovimientos() {
        return movimientos.findTop100ByOrderByFechaDesc().stream().limit(5).toList();
    }
}
