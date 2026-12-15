package com.inventario.repository;

import com.inventario.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    List<Proveedor> findByActivoTrueOrderByRazonSocialAsc();
    List<Proveedor> findByActivoFalseOrderByRazonSocialAsc();
    List<Proveedor> findAllByOrderByRazonSocialAsc();
    boolean existsByCuit(String cuit);
    boolean existsByCuitAndIdNot(String cuit, Long id);
}
