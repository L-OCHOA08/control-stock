package com.inventario.service;
import com.inventario.audit.Auditable;import com.inventario.dto.*;import com.inventario.model.*;import com.inventario.repository.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.math.*;import java.util.*;
@Service public class CajaService {
 private final CajaSesionRepository sesiones;private final CajaMovimientoRepository movimientos;
 public CajaService(CajaSesionRepository s,CajaMovimientoRepository m){sesiones=s;movimientos=m;}
 @Transactional(readOnly=true) public Optional<CajaSesion> cajaAbierta(String usuario){return sesiones.findFirstByUsuarioAperturaAndEstadoOrderByFechaAperturaDesc(usuario,EstadoCaja.ABIERTA);}
 @Transactional(readOnly=true) public List<CajaSesion> historial(){return sesiones.findAllByOrderByFechaAperturaDesc();}
 @Transactional(readOnly=true) public CajaSesion buscar(Long id){return sesiones.findById(id).orElseThrow(()->new IllegalArgumentException("La sesión de caja no existe."));}
 @Transactional(readOnly=true) public List<CajaMovimiento> movimientos(Long id){return movimientos.findBySesionIdOrderByFechaDesc(id);}
 @Transactional(readOnly=true) public BigDecimal total(Long id,TipoCajaMovimiento tipo){return movimientos.total(id,tipo);}
 @Transactional(readOnly=true) public BigDecimal saldoEsperado(Long id){CajaSesion c=buscar(id);return c.getSaldoInicial().add(total(id,TipoCajaMovimiento.INGRESO)).subtract(total(id,TipoCajaMovimiento.EGRESO));}
 @Transactional @Auditable(accion="APERTURAR_CAJA",entidad="CAJA",detalle="Apertura de sesión de caja") public CajaSesion abrir(String usuario,AperturaCajaForm f){if(f.getSaldoInicial()==null||f.getSaldoInicial().signum()<0||f.getSaldoInicial().scale()>2)throw new IllegalArgumentException("El saldo inicial debe ser cero o mayor y tener hasta dos decimales.");if(cajaAbierta(usuario).isPresent())throw new IllegalArgumentException("Ya tenés una caja abierta. Cerrala antes de abrir otra.");return sesiones.save(new CajaSesion(usuario,f.getSaldoInicial()));}
 @Transactional @Auditable(accion="REGISTRAR_INGRESO_CAJA",entidad="CAJA",detalle="Registro de ingreso manual en caja") public CajaMovimiento ingreso(Long id,String usuario,CajaMovimientoForm f){return registrar(id,usuario,f,TipoCajaMovimiento.INGRESO);}
 @Transactional @Auditable(accion="REGISTRAR_EGRESO_CAJA",entidad="CAJA",detalle="Registro de egreso manual en caja") public CajaMovimiento egreso(Long id,String usuario,CajaMovimientoForm f){return registrar(id,usuario,f,TipoCajaMovimiento.EGRESO);}
 private CajaMovimiento registrar(Long id,String usuario,CajaMovimientoForm f,TipoCajaMovimiento tipo){CajaSesion c=buscar(id);if(c.getEstado()!=EstadoCaja.ABIERTA||!c.getUsuarioApertura().equals(usuario))throw new IllegalArgumentException("Solo podés operar sobre tu propia caja abierta.");if(f.getConcepto()==null||f.getConcepto().isBlank()||f.getConcepto().trim().length()>120)throw new IllegalArgumentException("Ingresá un concepto de hasta 120 caracteres.");if(f.getImporte()==null||f.getImporte().signum()<=0||f.getImporte().scale()>2)throw new IllegalArgumentException("El importe debe ser mayor que cero y tener hasta dos decimales.");if(f.getMedio()==null||f.getMedio().isBlank()||f.getMedio().trim().length()>30)throw new IllegalArgumentException("Seleccioná un medio válido.");return movimientos.save(new CajaMovimiento(c,tipo,f.getConcepto().trim(),f.getImporte(),f.getMedio().trim(),usuario));}
 @Transactional
 @Auditable(accion="MOVIMIENTO_AUTOMATICO",entidad="CAJA",detalle="Movimiento de caja originado por una operación comercial")
 public void registrarAutomatico(String usuario,String origenTipo,Long origenId,TipoCajaMovimiento tipo,String concepto,BigDecimal importe,String medio){
  if(medio==null||!medio.trim().equalsIgnoreCase("efectivo")) return;
  if(usuario==null||usuario.isBlank()) throw new IllegalArgumentException("No se pudo identificar al usuario que realiza el movimiento de caja.");
  if(movimientos.existsByOrigenTipoAndOrigenId(origenTipo,origenId)) return;
  CajaSesion sesion=cajaAbierta(usuario).orElseThrow(()->new IllegalArgumentException("Para registrar una operación en efectivo necesitás tener una caja abierta."));
  if(concepto==null||concepto.isBlank()||importe==null||importe.signum()<=0) throw new IllegalArgumentException("Los datos del movimiento automático de caja no son válidos.");
  movimientos.save(new CajaMovimiento(sesion,tipo,concepto,importe,medio.trim(),usuario,origenTipo,origenId));
 }
 @Transactional @Auditable(accion="CERRAR_CAJA",entidad="CAJA",detalle="Cierre de sesión de caja") public CajaSesion cerrar(Long id,String usuario,CierreCajaForm f){CajaSesion c=buscar(id);if(c.getEstado()!=EstadoCaja.ABIERTA||!c.getUsuarioApertura().equals(usuario))throw new IllegalArgumentException("Solo podés cerrar tu propia caja abierta.");if(f.getSaldoReal()==null||f.getSaldoReal().signum()<0||f.getSaldoReal().scale()>2)throw new IllegalArgumentException("Ingresá un saldo contado válido.");if(f.getObservaciones()!=null&&f.getObservaciones().length()>500)throw new IllegalArgumentException("Las observaciones no pueden superar 500 caracteres.");c.cerrar(saldoEsperado(id),f.getSaldoReal(),f.getObservaciones());return c;}
}
