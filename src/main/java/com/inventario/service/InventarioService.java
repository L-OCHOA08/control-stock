package com.inventario.service;

import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class InventarioService {
    private final ExistenciaRepository existencias;
    private final MovimientoStockRepository movimientos;
    private final ProductoRepository productos;
    private final DepositoRepository depositos;

    public InventarioService(ExistenciaRepository existencias, MovimientoStockRepository movimientos,
                             ProductoRepository productos, DepositoRepository depositos) {
        this.existencias=existencias; this.movimientos=movimientos;
        this.productos=productos; this.depositos=depositos;
    }

    @Transactional(readOnly = true)
    public List<Existencia> listarExistencias(Long depositoId) {
        return existencias.listarPorDeposito(depositoId);
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> listarMovimientosRecientes() {
        return movimientos.findTop100ByOrderByFechaDesc();
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "REGISTRAR_MOVIMIENTO", entidad = "INVENTARIO", detalle = "Movimiento manual de inventario")
    public void registrarMovimiento(Long productoId, Long depositoId, TipoMovimiento tipo,
                                    BigDecimal cantidad, String observacion, String referencia, Usuario usuario) {
        if (productoId == null) throw new IllegalArgumentException("Seleccioná un producto.");
        if (depositoId == null) throw new IllegalArgumentException("Seleccioná un depósito.");
        if (tipo == null) throw new IllegalArgumentException("Seleccioná un tipo de movimiento.");
        if (cantidad == null || cantidad.signum() <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");

        if (tipo == TipoMovimiento.TRANSFERENCIA_ENTRADA || tipo == TipoMovimiento.TRANSFERENCIA_SALIDA)
            throw new IllegalArgumentException("Las transferencias se deben realizar desde el módulo de Transferencias.");
        if (tipo == TipoMovimiento.DEVOLUCION_CLIENTE || tipo == TipoMovimiento.DEVOLUCION_PROVEEDOR)
            throw new IllegalArgumentException("Las devoluciones deben registrarse desde el módulo de Devoluciones para vincularlas con su operación original.");

        Producto producto = productos.findById(productoId)
            .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        if (!producto.isActivo()) throw new IllegalArgumentException("No se pueden registrar movimientos de un producto inactivo.");

        Deposito deposito = depositos.findByIdAndActivoTrue(depositoId)
            .orElseThrow(() -> new IllegalArgumentException("El depósito no existe o está inactivo."));

        Existencia existencia = existencias.buscarParaActualizar(productoId, depositoId)
            .orElseThrow(() -> new IllegalArgumentException("No existe stock inicial para ese producto y depósito."));

        boolean entrada = switch (tipo) {
            case COMPRA, DEVOLUCION_CLIENTE, AJUSTE_POSITIVO -> true;
            case VENTA, DEVOLUCION_PROVEEDOR, MERMA, AJUSTE_NEGATIVO -> false;
            case TRANSFERENCIA_SALIDA, TRANSFERENCIA_ENTRADA -> throw new IllegalArgumentException("Tipo de movimiento no permitido.");
        };

        if (entrada) existencia.sumar(cantidad);
        else existencia.restar(cantidad);

        movimientos.save(new MovimientoStock(producto, deposito, tipo, cantidad,
            existencia.getCantidad(), limpiar(observacion), limpiar(referencia), usuario));
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "CREAR_EXISTENCIA", entidad = "INVENTARIO", detalle = "Carga inicial de existencia")
    public void crearExistenciaInicial(Long productoId, Long depositoId,
                                       BigDecimal cantidadInicial, BigDecimal stockMinimo) {
        var producto=productos.findById(productoId)
            .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        var deposito=depositos.findByIdAndActivoTrue(depositoId)
            .orElseThrow(() -> new IllegalArgumentException("El depósito no existe o está inactivo."));
        if (!producto.isActivo()) throw new IllegalArgumentException("No se puede asignar stock a un producto inactivo.");
        if (cantidadInicial == null || cantidadInicial.signum() < 0)
            throw new IllegalArgumentException("La cantidad inicial no puede ser negativa.");
        if (stockMinimo == null || stockMinimo.signum() < 0)
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
        if (existencias.findByProductoIdAndDepositoId(productoId,depositoId).isPresent())
            throw new IllegalArgumentException("Ese producto ya tiene una existencia registrada en este depósito.");
        existencias.save(new Existencia(producto, deposito, cantidadInicial, stockMinimo));
        if (cantidadInicial.signum() > 0) {
            movimientos.save(new MovimientoStock(producto, deposito, TipoMovimiento.AJUSTE_POSITIVO,
                cantidadInicial, cantidadInicial, "Carga de stock inicial", "STOCK-INICIAL", null));
        }
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
