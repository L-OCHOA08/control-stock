package com.inventario.repository;

import com.inventario.model.MovimientoStock;
import com.inventario.model.TipoMovimiento;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {

    @EntityGraph(attributePaths = {"producto", "deposito", "usuario"})
    List<MovimientoStock> findTop100ByOrderByFechaDesc();

    List<MovimientoStock> findByProductoIdAndDepositoIdOrderByFechaDesc(Long productoId, Long depositoId);

    @EntityGraph(attributePaths = {"producto", "deposito", "usuario"})
    @Query("select m from MovimientoStock m " +
           "where (:productoId is null or m.producto.id=:productoId) " +
           "and (:depositoId is null or m.deposito.id=:depositoId) " +
           "and (:tipo is null or m.tipo=:tipo) " +
           "and (:desde is null or m.fecha>=:desde) " +
           "and (:hasta is null or m.fecha<=:hasta) " +
           "order by m.fecha desc")
    List<MovimientoStock> buscarConFiltros(@Param("productoId") Long productoId,
           @Param("depositoId") Long depositoId, @Param("tipo") TipoMovimiento tipo,
           @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
