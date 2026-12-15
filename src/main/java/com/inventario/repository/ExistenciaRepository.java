package com.inventario.repository;

import com.inventario.model.Existencia;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface ExistenciaRepository extends JpaRepository<Existencia,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Existencia e where e.producto.id=:productoId and e.deposito.id=:depositoId")
    Optional<Existencia> buscarParaActualizar(@Param("productoId") Long productoId, @Param("depositoId") Long depositoId);

    Optional<Existencia> findByProductoIdAndDepositoId(Long productoId, Long depositoId);

    @Query("select e from Existencia e join fetch e.producto p join fetch e.deposito d " +
           "where e.deposito.id=:depositoId order by p.descripcion")
    List<Existencia> listarPorDeposito(@Param("depositoId") Long depositoId);

    @Query("select e from Existencia e join fetch e.producto p join fetch e.deposito d " +
           "where p.activo=true and d.activo=true order by d.nombre, p.descripcion")
    List<Existencia> listarInventarioActivo();

    boolean existsByDepositoId(Long depositoId);
}
