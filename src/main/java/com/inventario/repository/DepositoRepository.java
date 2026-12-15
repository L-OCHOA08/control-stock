package com.inventario.repository;

import com.inventario.model.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DepositoRepository extends JpaRepository<Deposito, Long> {
    long countByActivoTrue();
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
    List<Deposito> findByActivoTrueOrderByNombreAsc();
    List<Deposito> findByActivoFalseOrderByNombreAsc();
    Optional<Deposito> findByIdAndActivoTrue(Long id);
}
