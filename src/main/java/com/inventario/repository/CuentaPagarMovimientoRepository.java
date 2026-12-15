package com.inventario.repository;

import com.inventario.model.CuentaPagarMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.math.BigDecimal;

public interface CuentaPagarMovimientoRepository extends JpaRepository<CuentaPagarMovimiento,Long> {

    @Query("select coalesce(sum(case when m.tipo = :cargo then m.importe else -m.importe end), 0) from CuentaPagarMovimiento m")
    BigDecimal saldoGlobal(@Param("cargo") com.inventario.model.TipoCuentaMovimiento cargo);

    @Query("select m from CuentaPagarMovimiento m join fetch m.proveedor left join fetch m.compra where m.proveedor.id=:id order by m.fecha desc, m.id desc")
    List<CuentaPagarMovimiento> movimientosProveedor(@Param("id") Long id);
    @Query("select m from CuentaPagarMovimiento m join fetch m.proveedor left join fetch m.compra order by m.fecha desc, m.id desc")
    List<CuentaPagarMovimiento> todos();
}
