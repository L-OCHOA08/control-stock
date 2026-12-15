package com.inventario.service;

import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferenciaService {
    private final TransferenciaRepository transferencias;
    private final DepositoRepository depositos;
    private final ProductoRepository productos;
    private final ExistenciaRepository existencias;
    private final MovimientoStockRepository movimientos;

    public TransferenciaService(TransferenciaRepository transferencias, DepositoRepository depositos,
                                ProductoRepository productos, ExistenciaRepository existencias,
                                MovimientoStockRepository movimientos) {
        this.transferencias = transferencias;
        this.depositos = depositos;
        this.productos = productos;
        this.existencias = existencias;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public List<Transferencia> listar() {
        return transferencias.findAllByOrderByCreadaDesc();
    }

    @Transactional(readOnly = true)
    public Transferencia buscar(Long id) {
        return transferencias.findWithDetailsById(id)
            .orElseThrow(() -> new IllegalArgumentException("La transferencia no existe."));
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "TRANSFERENCIA", detalle = "Transferencia registrada como borrador")
    public Transferencia crear(Long origenId, Long destinoId, Long productoId, BigDecimal cantidad) {
        if (origenId == null || destinoId == null || productoId == null)
            throw new IllegalArgumentException("Completá todos los datos de la transferencia.");
        if (origenId.equals(destinoId))
            throw new IllegalArgumentException("El depósito de origen y destino deben ser distintos.");
        if (cantidad == null || cantidad.signum() <= 0 || cantidad.scale() > 3)
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero y admitir hasta 3 decimales.");

        Deposito origen = depositos.findByIdAndActivoTrue(origenId)
            .orElseThrow(() -> new IllegalArgumentException("El depósito de origen no existe o está inactivo."));
        Deposito destino = depositos.findByIdAndActivoTrue(destinoId)
            .orElseThrow(() -> new IllegalArgumentException("El depósito de destino no existe o está inactivo."));
        Producto producto = productos.findById(productoId)
            .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        if (!producto.isActivo()) throw new IllegalArgumentException("No se puede transferir un producto inactivo.");

        Transferencia transferencia = new Transferencia(origen, destino);
        transferencia.agregarDetalle(new TransferenciaDetalle(producto, cantidad));
        return transferencias.save(transferencia);
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "ENVIAR", entidad = "TRANSFERENCIA", detalle = "Envío de transferencia y descuento en origen")
    public void enviar(Long id) {
        Transferencia transferencia = cargarParaOperacion(id);
        if (transferencia.getEstado() != EstadoTransferencia.BORRADOR)
            throw new IllegalArgumentException("Solo se pueden enviar transferencias en estado BORRADOR.");

        for (TransferenciaDetalle detalle : transferencia.getDetalles()) {
            Existencia origen = existencias.buscarParaActualizar(detalle.getProducto().getId(), transferencia.getOrigen().getId())
                .orElseThrow(() -> new IllegalArgumentException("No existe stock del producto en el depósito de origen."));
            origen.restar(detalle.getCantidad());
            movimientos.save(new MovimientoStock(detalle.getProducto(), transferencia.getOrigen(),
                TipoMovimiento.TRANSFERENCIA_SALIDA, detalle.getCantidad(), origen.getCantidad(),
                "Salida por transferencia #" + transferencia.getId(), "TRANSFERENCIA-" + transferencia.getId(), null));
        }
        transferencia.marcarEnTransito();
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "RECIBIR", entidad = "TRANSFERENCIA", detalle = "Recepción de transferencia en destino")
    public void recibir(Long id) {
        Transferencia transferencia = cargarParaOperacion(id);
        if (transferencia.getEstado() != EstadoTransferencia.EN_TRANSITO)
            throw new IllegalArgumentException("Solo se pueden recibir transferencias que estén EN_TRANSITO.");

        for (TransferenciaDetalle detalle : transferencia.getDetalles()) {
            Long productoId = detalle.getProducto().getId();
            Long depositoId = transferencia.getDestino().getId();
            Existencia destino = existencias.buscarParaActualizar(productoId, depositoId).orElse(null);
            if (destino == null) {
                destino = existencias.save(new Existencia(detalle.getProducto(), transferencia.getDestino(),
                    BigDecimal.ZERO, BigDecimal.ZERO));
            }
            destino.sumar(detalle.getCantidad());
            movimientos.save(new MovimientoStock(detalle.getProducto(), transferencia.getDestino(),
                TipoMovimiento.TRANSFERENCIA_ENTRADA, detalle.getCantidad(), destino.getCantidad(),
                "Entrada por transferencia #" + transferencia.getId(), "TRANSFERENCIA-" + transferencia.getId(), null));
        }
        transferencia.marcarRecibida();
    }

    private Transferencia cargarParaOperacion(Long id) {
        return transferencias.buscarParaActualizar(id)
            .orElseThrow(() -> new IllegalArgumentException("La transferencia no existe."));
    }
}
