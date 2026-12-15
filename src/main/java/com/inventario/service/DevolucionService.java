package com.inventario.service;

import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import java.math.BigDecimal;
import java.util.List;

@Service
public class DevolucionService {
    private final DevolucionRepository devoluciones;
    private final VentaRepository ventas;
    private final CompraRepository compras;
    private final ExistenciaRepository existencias;
    private final MovimientoStockRepository movimientos;

    public DevolucionService(DevolucionRepository devoluciones, VentaRepository ventas,
            CompraRepository compras, ExistenciaRepository existencias,
            MovimientoStockRepository movimientos) {
        this.devoluciones = devoluciones;
        this.ventas = ventas;
        this.compras = compras;
        this.existencias = existencias;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public List<Devolucion> listar() { return devoluciones.findAllByOrderByCreadaDesc(); }

    @Transactional(readOnly = true)
    public Devolucion buscar(Long id) {
        return devoluciones.findWithRelationsById(id)
                .orElseThrow(() -> new IllegalArgumentException("La devolución no existe."));
    }

    @Transactional(readOnly = true)
    public List<Venta> ventasDisponibles() {
        return ventas.findAllByOrderByCreadaDesc().stream()
                .filter(v -> v.getEstado() == EstadoVenta.CONFIRMADA).toList();
    }

    @Transactional(readOnly = true)
    public List<Compra> comprasDisponibles() {
        return compras.findAllByOrderByCreadaDesc().stream()
                .filter(c -> c.getEstado() == EstadoCompra.RECIBIDA).toList();
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "DEVOLUCION", detalle = "Devolución registrada como borrador")
    public Devolucion crear(TipoDevolucion tipo, Long operacionId, Long detalleId, BigDecimal cantidad, String motivo) {
        validarCantidad(cantidad);
        if (tipo == null || operacionId == null) {
            throw new IllegalArgumentException("Seleccioná el tipo y la operación de origen.");
        }
        if (tipo == TipoDevolucion.CLIENTE) {
            Venta venta = ventas.findWithRelationsById(operacionId)
                    .orElseThrow(() -> new IllegalArgumentException("La venta indicada no existe."));
            if (venta.getEstado() != EstadoVenta.CONFIRMADA)
                throw new IllegalArgumentException("Solo se pueden devolver ventas confirmadas.");
            VentaDetalle linea = seleccionarLineaVenta(venta, detalleId);
            return devoluciones.save(new Devolucion(tipo, venta, null, linea, null, cantidad, motivo));
        }
        Compra compra = compras.findWithRelationsById(operacionId)
                .orElseThrow(() -> new IllegalArgumentException("La compra indicada no existe."));
        if (compra.getEstado() != EstadoCompra.RECIBIDA)
            throw new IllegalArgumentException("Solo se puede devolver mercadería de compras recibidas.");
        CompraDetalle linea = seleccionarLineaCompra(compra, detalleId);
        return devoluciones.save(new Devolucion(tipo, null, compra, null, linea, cantidad, motivo));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @com.inventario.audit.Auditable(accion = "PROCESAR", entidad = "DEVOLUCION", detalle = "Procesamiento de devolución y actualización de stock")
    public void procesar(Long id, Usuario usuario) {
        Devolucion devolucion = devoluciones.buscarParaActualizar(id)
                .orElseThrow(() -> new IllegalArgumentException("La devolución no existe."));
        if (devolucion.getEstado() != EstadoDevolucion.BORRADOR)
            throw new IllegalArgumentException("Esta devolución ya fue procesada.");

        Producto producto;
        Deposito deposito;
        String referencia;
        TipoMovimiento tipoMovimiento;
        BigDecimal cantidad = devolucion.getCantidad();

        if (devolucion.getTipo() == TipoDevolucion.CLIENTE) {
            // El bloqueo de la venta serializa devoluciones simultáneas de la misma operación.
            Venta venta = ventas.buscarParaActualizar(devolucion.getVenta().getId())
                    .orElseThrow(() -> new IllegalArgumentException("La venta de origen ya no existe."));
            if (venta.getEstado() != EstadoVenta.CONFIRMADA)
                throw new IllegalArgumentException("La venta de origen no está confirmada.");
            VentaDetalle linea = devolucion.getVentaDetalle();
            BigDecimal cantidadOriginal = linea == null ? venta.getCantidad() : linea.getCantidad();
            BigDecimal yaDevuelta = linea == null ? devoluciones.cantidadProcesadaDeVenta(venta.getId(), EstadoDevolucion.PROCESADA)
                    : devoluciones.cantidadProcesadaDeVentaDetalle(venta.getId(), linea.getId(), EstadoDevolucion.PROCESADA);
            BigDecimal restante = cantidadOriginal.subtract(yaDevuelta);
            if (cantidad.compareTo(restante) > 0)
                throw new IllegalArgumentException("La cantidad supera lo pendiente de devolución. Disponible para devolver: " + restante);
            producto = linea == null ? venta.getProducto() : linea.getProducto();
            deposito = venta.getDeposito();
            Existencia existencia = existencias.buscarParaActualizar(producto.getId(), deposito.getId()).orElse(null);
            if (existencia == null) {
                existencia = existencias.save(new Existencia(producto, deposito, BigDecimal.ZERO, BigDecimal.ZERO));
            }
            existencia.sumar(cantidad);
            tipoMovimiento = TipoMovimiento.DEVOLUCION_CLIENTE;
            referencia = "DEV-CLI-" + devolucion.getId();
        } else {
            // El bloqueo de la compra serializa devoluciones simultáneas al proveedor.
            Compra compra = compras.buscarParaActualizar(devolucion.getCompra().getId())
                    .orElseThrow(() -> new IllegalArgumentException("La compra de origen ya no existe."));
            if (compra.getEstado() != EstadoCompra.RECIBIDA)
                throw new IllegalArgumentException("La compra de origen no fue recibida.");
            CompraDetalle linea = devolucion.getCompraDetalle();
            BigDecimal cantidadOriginal = linea == null ? compra.getCantidad() : linea.getCantidad();
            BigDecimal yaDevuelta = linea == null ? devoluciones.cantidadProcesadaDeCompra(compra.getId(), EstadoDevolucion.PROCESADA)
                    : devoluciones.cantidadProcesadaDeCompraDetalle(compra.getId(), linea.getId(), EstadoDevolucion.PROCESADA);
            BigDecimal restante = cantidadOriginal.subtract(yaDevuelta);
            if (cantidad.compareTo(restante) > 0)
                throw new IllegalArgumentException("La cantidad supera lo pendiente de devolución. Disponible para devolver: " + restante);
            producto = linea == null ? compra.getProducto() : linea.getProducto();
            deposito = compra.getDeposito();
            Existencia existencia = existencias.buscarParaActualizar(producto.getId(), deposito.getId())
                    .orElseThrow(() -> new IllegalArgumentException("No existe stock de ese producto en el depósito de origen."));
            if (existencia.getCantidad().compareTo(cantidad) < 0)
                throw new IllegalArgumentException("Stock insuficiente para devolver al proveedor. Disponible: " + existencia.getCantidad());
            existencia.restar(cantidad);
            tipoMovimiento = TipoMovimiento.DEVOLUCION_PROVEEDOR;
            referencia = "DEV-PROV-" + devolucion.getId();
        }

        devolucion.procesar(usuario);
        movimientos.save(new MovimientoStock(producto, deposito, tipoMovimiento, cantidad,
                existencias.findByProductoIdAndDepositoId(producto.getId(), deposito.getId())
                        .orElseThrow().getCantidad(),
                devolucion.getMotivo() == null ? "Devolución #" + devolucion.getId() : devolucion.getMotivo(),
                referencia, usuario));
    }

    private VentaDetalle seleccionarLineaVenta(Venta venta, Long detalleId) {
        List<VentaDetalle> lineas = venta.getDetalles();
        if (detalleId == null) {
            if (lineas.size() > 0 && lineas.get(0).getId() != null)
                throw new IllegalArgumentException("Seleccioná el producto de la venta que se va a devolver.");
            return null;
        }
        return lineas.stream().filter(l -> detalleId.equals(l.getId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no pertenece a esa venta."));
    }

    private CompraDetalle seleccionarLineaCompra(Compra compra, Long detalleId) {
        List<CompraDetalle> lineas = compra.getDetalles();
        if (detalleId == null) {
            if (lineas.size() > 0 && lineas.get(0).getId() != null)
                throw new IllegalArgumentException("Seleccioná el producto de la compra que se va a devolver.");
            return null;
        }
        return lineas.stream().filter(l -> detalleId.equals(l.getId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no pertenece a esa compra."));
    }

    private void validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0 || cantidad.scale() > 3)
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero y admitir hasta 3 decimales.");
    }
}
