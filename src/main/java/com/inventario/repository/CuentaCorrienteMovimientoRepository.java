package com.inventario.repository;
import com.inventario.model.CuentaCorrienteMovimiento; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.List; import java.math.BigDecimal;
public interface CuentaCorrienteMovimientoRepository extends JpaRepository<CuentaCorrienteMovimiento,Long>{

 @Query("select coalesce(sum(case when m.tipo = :cargo then m.importe else -m.importe end), 0) from CuentaCorrienteMovimiento m")
 BigDecimal saldoGlobal(@Param("cargo") com.inventario.model.TipoCuentaMovimiento cargo);
 @Query("select m from CuentaCorrienteMovimiento m join fetch m.cliente left join fetch m.venta where m.cliente.id=:id order by m.fecha desc,m.id desc") List<CuentaCorrienteMovimiento> movimientosCliente(@Param("id") Long id);
}
