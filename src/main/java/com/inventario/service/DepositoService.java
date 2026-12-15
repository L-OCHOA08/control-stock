package com.inventario.service;

import com.inventario.dto.DepositoForm;
import com.inventario.model.Deposito;
import com.inventario.repository.DepositoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DepositoService {
    private final DepositoRepository depositos;
    public DepositoService(DepositoRepository depositos) { this.depositos=depositos; }
    @Transactional(readOnly=true) public List<Deposito> listarActivos(){return depositos.findByActivoTrueOrderByNombreAsc();}
    @Transactional(readOnly=true) public List<Deposito> listarInactivos(){return depositos.findByActivoFalseOrderByNombreAsc();}
    @Transactional(readOnly=true) public Deposito buscar(Long id){return depositos.findById(id).orElseThrow(()->new IllegalArgumentException("El depósito no existe."));}
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "DEPOSITO", detalle = "Alta de depósito")
    @Transactional public void crear(DepositoForm f){
        validarCodigo(f.getCodigo(), null);
        depositos.save(new Deposito(f.getCodigo(),f.getNombre(),f.getTipo(),f.getDireccion()));
    }
    @com.inventario.audit.Auditable(accion = "MODIFICAR", entidad = "DEPOSITO", detalle = "Actualización de depósito")
    @Transactional public void actualizar(Long id, DepositoForm f){
        Deposito d=buscar(id); validarCodigo(f.getCodigo(),id);
        d.actualizar(f.getCodigo(),f.getNombre(),f.getTipo(),f.getDireccion());
    }
    @com.inventario.audit.Auditable(accion = "DESACTIVAR", entidad = "DEPOSITO", detalle = "Desactivación lógica de depósito")
    @Transactional public void desactivar(Long id){buscar(id).desactivar();}
    @com.inventario.audit.Auditable(accion = "REACTIVAR", entidad = "DEPOSITO", detalle = "Reactivación de depósito")
    @Transactional public void reactivar(Long id){buscar(id).reactivar();}
    @Transactional(readOnly=true) public DepositoForm convertirAForm(Deposito d){
        DepositoForm f=new DepositoForm(); f.setCodigo(d.getCodigo()); f.setNombre(d.getNombre()); f.setTipo(d.getTipo()); f.setDireccion(d.getDireccion()); return f;
    }
    private void validarCodigo(String codigo, Long id){
        boolean duplicado=id==null?depositos.existsByCodigoIgnoreCase(codigo):depositos.existsByCodigoIgnoreCaseAndIdNot(codigo,id);
        if(duplicado) throw new IllegalArgumentException("Ya existe un depósito con ese código.");
    }
}
