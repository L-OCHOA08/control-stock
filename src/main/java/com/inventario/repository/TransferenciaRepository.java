package com.inventario.repository;

import com.inventario.model.Transferencia;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {
    @EntityGraph(attributePaths = {"origen", "destino", "detalles", "detalles.producto"})
    List<Transferencia> findAllByOrderByCreadaDesc();

    @EntityGraph(attributePaths = {"origen", "destino", "detalles", "detalles.producto"})
    Optional<Transferencia> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select distinct t from Transferencia t left join fetch t.detalles d left join fetch d.producto " +
           "join fetch t.origen join fetch t.destino where t.id = :id")
    Optional<Transferencia> buscarParaActualizar(@Param("id") Long id);
}
