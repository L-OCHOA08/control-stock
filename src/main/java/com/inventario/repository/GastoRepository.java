package com.inventario.repository;

import com.inventario.model.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GastoRepository extends JpaRepository<Gasto, Long> {
    List<Gasto> findAllByOrderByFechaDescIdDesc();
    List<Gasto> findByFechaBetweenOrderByFechaDescIdDesc(LocalDate desde, LocalDate hasta);
    List<Gasto> findByCategoriaOrderByFechaDescIdDesc(String categoria);
    List<Gasto> findByCategoriaAndFechaBetweenOrderByFechaDescIdDesc(String categoria, LocalDate desde, LocalDate hasta);
    @Query("select coalesce(sum(g.importe), 0) from Gasto g where g.fecha between :desde and :hasta")
    BigDecimal totalEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select count(g) from Gasto g where g.fecha between :desde and :hasta")
    long cantidadEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select distinct g.categoria from Gasto g order by g.categoria")
    List<String> findDistinctCategorias();
}
