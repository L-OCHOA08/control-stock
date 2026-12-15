package com.inventario.repository;

import com.inventario.model.Venta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.inventario.model.EstadoVenta;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    @EntityGraph(attributePaths = {"deposito", "producto", "vendedor", "cliente", "detalles", "detalles.producto"})
    List<Venta> findAllByOrderByCreadaDesc();

    @EntityGraph(attributePaths = {"deposito", "producto", "vendedor", "cliente", "detalles", "detalles.producto"})
    Optional<Venta> findWithRelationsById(Long id);


    @Query("select coalesce(sum(v.total), 0) from Venta v where v.estado = :estado and v.confirmada between :desde and :hasta")
    BigDecimal totalConfirmadoEntre(@Param("estado") EstadoVenta estado, @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    long countByEstadoAndConfirmadaBetween(EstadoVenta estado, LocalDateTime desde, LocalDateTime hasta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v join fetch v.deposito join fetch v.producto left join fetch v.detalles det left join fetch det.producto where v.id = :id")
    Optional<Venta> buscarParaActualizar(@Param("id") Long id);
}
