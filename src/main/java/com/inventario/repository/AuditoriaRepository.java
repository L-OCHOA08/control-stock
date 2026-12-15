package com.inventario.repository;

import com.inventario.model.AuditoriaEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AuditoriaRepository extends JpaRepository<AuditoriaEvento, Long> {
    @Query("select a from AuditoriaEvento a where " +
           "(:usuario is null or lower(a.usuario) like lower(concat('%', :usuario, '%'))) and " +
           "(:entidad is null or a.entidad = :entidad) and " +
           "(:accion is null or a.accion = :accion) and " +
           "(:desde is null or a.fecha >= :desde) and " +
           "(:hasta is null or a.fecha <= :hasta) " +
           "order by a.fecha desc")
    List<AuditoriaEvento> buscar(@Param("usuario") String usuario, @Param("entidad") String entidad,
            @Param("accion") String accion, @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
