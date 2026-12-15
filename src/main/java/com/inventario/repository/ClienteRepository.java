package com.inventario.repository;
import com.inventario.model.Cliente; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ClienteRepository extends JpaRepository<Cliente,Long>{ List<Cliente> findAllByOrderByNombreAsc(); List<Cliente> findByActivoTrueOrderByNombreAsc(); boolean existsByDocumentoIgnoreCase(String documento); boolean existsByDocumentoIgnoreCaseAndIdNot(String documento,Long id); }
