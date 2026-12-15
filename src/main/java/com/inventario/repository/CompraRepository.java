package com.inventario.repository;

import com.inventario.model.Compra;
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
import com.inventario.model.EstadoCompra;

public interface CompraRepository extends JpaRepository<Compra, Long> {
    @EntityGraph(attributePaths = {"proveedor", "deposito", "producto", "detalles", "detalles.producto"})
    List<Compra> findAllByOrderByCreadaDesc();

    @EntityGraph(attributePaths = {"proveedor", "deposito", "producto", "detalles", "detalles.producto"})
    Optional<Compra> findWithRelationsById(Long id);


    @Query("select coalesce(sum(c.total), 0) from Compra c where c.estado = :estado and c.recibida between :desde and :hasta")
    BigDecimal totalRecibidoEntre(@Param("estado") EstadoCompra estado, @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    long countByEstadoAndRecibidaBetween(EstadoCompra estado, LocalDateTime desde, LocalDateTime hasta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compra c join fetch c.proveedor join fetch c.deposito join fetch c.producto left join fetch c.detalles det left join fetch det.producto where c.id = :id")
    Optional<Compra> buscarParaActualizar(@Param("id") Long id);
}
