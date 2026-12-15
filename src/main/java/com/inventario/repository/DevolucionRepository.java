package com.inventario.repository;

import com.inventario.model.Devolucion;
import com.inventario.model.EstadoDevolucion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {
    @EntityGraph(attributePaths = {"venta", "venta.producto", "venta.deposito", "ventaDetalle", "ventaDetalle.producto", "compra", "compra.producto", "compra.deposito", "compraDetalle", "compraDetalle.producto", "usuario"})
    List<Devolucion> findAllByOrderByCreadaDesc();

    @EntityGraph(attributePaths = {"venta", "venta.producto", "venta.deposito", "ventaDetalle", "ventaDetalle.producto", "compra", "compra.producto", "compra.deposito", "compraDetalle", "compraDetalle.producto", "usuario"})
    Optional<Devolucion> findWithRelationsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"venta", "venta.producto", "venta.deposito", "ventaDetalle", "ventaDetalle.producto", "compra", "compra.producto", "compra.deposito", "compraDetalle", "compraDetalle.producto", "usuario"})
    Optional<Devolucion> findForUpdateById(Long id);

    default Optional<Devolucion> buscarParaActualizar(Long id) {
        return findForUpdateById(id);
    }

    @Query("select coalesce(sum(d.cantidad), 0) from Devolucion d where d.venta.id = :ventaId and d.estado = :estado")
    BigDecimal cantidadProcesadaDeVenta(@Param("ventaId") Long ventaId, @Param("estado") EstadoDevolucion estado);

    @Query("select coalesce(sum(d.cantidad), 0) from Devolucion d where d.compra.id = :compraId and d.estado = :estado")
    BigDecimal cantidadProcesadaDeCompra(@Param("compraId") Long compraId, @Param("estado") EstadoDevolucion estado);

    @Query("select coalesce(sum(d.cantidad), 0) from Devolucion d left join d.ventaDetalle vd where d.venta.id = :operacionId and d.estado = :estado and (vd.id = :detalleId or vd is null)")
    BigDecimal cantidadProcesadaDeVentaDetalle(@Param("operacionId") Long operacionId, @Param("detalleId") Long detalleId, @Param("estado") EstadoDevolucion estado);

    @Query("select coalesce(sum(d.cantidad), 0) from Devolucion d left join d.compraDetalle cd where d.compra.id = :operacionId and d.estado = :estado and (cd.id = :detalleId or cd is null)")
    BigDecimal cantidadProcesadaDeCompraDetalle(@Param("operacionId") Long operacionId, @Param("detalleId") Long detalleId, @Param("estado") EstadoDevolucion estado);
}
