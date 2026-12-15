package com.inventario.repository;
import com.inventario.model.*;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface CajaSesionRepository extends JpaRepository<CajaSesion,Long>{Optional<CajaSesion> findFirstByUsuarioAperturaAndEstadoOrderByFechaAperturaDesc(String usuario,EstadoCaja estado);List<CajaSesion> findAllByOrderByFechaAperturaDesc();}
