package com.inventario.service;

import com.inventario.dto.ProveedorForm;
import com.inventario.model.Proveedor;
import com.inventario.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProveedorService {
    private final ProveedorRepository repo;
    public ProveedorService(ProveedorRepository repo) { this.repo = repo; }
    @Transactional(readOnly = true) public List<Proveedor> listarActivos() { return repo.findByActivoTrueOrderByRazonSocialAsc(); }
    @Transactional(readOnly = true) public List<Proveedor> listarInactivos() { return repo.findByActivoFalseOrderByRazonSocialAsc(); }
    @Transactional(readOnly = true) public Proveedor buscar(Long id) { return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("El proveedor no existe.")); }
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "PROVEEDOR", detalle = "Alta de proveedor")
    public void crear(ProveedorForm f) {
        String cuit = normalizar(f.getCuit()); validarCuit(cuit, null);
        repo.save(new Proveedor(f.getRazonSocial().trim(), cuit, normalizar(f.getEmail()), normalizar(f.getTelefono()), normalizar(f.getDireccion())));
    }
    @com.inventario.audit.Auditable(accion = "MODIFICAR", entidad = "PROVEEDOR", detalle = "Actualización de proveedor")
    public void actualizar(Long id, ProveedorForm f) {
        Proveedor p = buscar(id); String cuit = normalizar(f.getCuit()); validarCuit(cuit, id);
        p.actualizar(f.getRazonSocial().trim(), cuit, normalizar(f.getEmail()), normalizar(f.getTelefono()), normalizar(f.getDireccion()));
    }
    @com.inventario.audit.Auditable(accion = "DESACTIVAR", entidad = "PROVEEDOR", detalle = "Desactivación lógica de proveedor")
    public void desactivar(Long id) { buscar(id).desactivar(); }
    @com.inventario.audit.Auditable(accion = "REACTIVAR", entidad = "PROVEEDOR", detalle = "Reactivación de proveedor")
    public void reactivar(Long id) { buscar(id).reactivar(); }
    @Transactional(readOnly = true) public ProveedorForm convertirAForm(Proveedor p) {
        ProveedorForm f = new ProveedorForm(); f.setRazonSocial(p.getRazonSocial()); f.setCuit(p.getCuit()); f.setEmail(p.getEmail()); f.setTelefono(p.getTelefono()); f.setDireccion(p.getDireccion()); return f;
    }
    private void validarCuit(String cuit, Long id) {
        if (cuit == null) return;
        boolean existe = id == null ? repo.existsByCuit(cuit) : repo.existsByCuitAndIdNot(cuit, id);
        if (existe) throw new IllegalArgumentException("Ya existe un proveedor con ese CUIT.");
    }
    private String normalizar(String v) { return v == null || v.isBlank() ? null : v.trim(); }
}
