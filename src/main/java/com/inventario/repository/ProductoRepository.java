package com.inventario.repository;

import com.inventario.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findBySku(String sku);
    long countByActivoTrue();
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, Long id);
    boolean existsByCodigoBarras(String codigoBarras);
    boolean existsByCodigoBarrasAndIdNot(String codigoBarras, Long id);

    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor WHERE p.id = :id")
    Optional<Producto> buscarPorIdConRelaciones(@Param("id") Long id);

    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor " +
           "WHERE p.activo = true AND (:termino IS NULL OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.codigoBarras) LIKE LOWER(CONCAT('%', :termino, '%'))) " +
           "ORDER BY p.descripcion ASC")
    List<Producto> buscarActivos(@Param("termino") String termino);

    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor " +
           "WHERE p.activo = false AND (:termino IS NULL OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.codigoBarras) LIKE LOWER(CONCAT('%', :termino, '%'))) " +
           "ORDER BY p.descripcion ASC")
    List<Producto> buscarInactivos(@Param("termino") String termino);
}
