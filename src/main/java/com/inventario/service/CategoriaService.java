package com.inventario.service;

import com.inventario.dto.CategoriaForm;
import com.inventario.model.Categoria;
import com.inventario.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CategoriaService {
    private final CategoriaRepository repo;
    public CategoriaService(CategoriaRepository repo) { this.repo = repo; }
    @Transactional(readOnly = true) public List<Categoria> listarActivas() { return repo.findByActivoTrueOrderByNombreAsc(); }
    @Transactional(readOnly = true) public List<Categoria> listarInactivas() { return repo.findByActivoFalseOrderByNombreAsc(); }
    @Transactional(readOnly = true) public Categoria buscar(Long id) { return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("La categoría no existe.")); }
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "CATEGORIA", detalle = "Alta de categoría")
    public void crear(CategoriaForm f) {
        String nombre = f.getNombre().trim(); validarNombre(nombre, null);
        repo.save(new Categoria(nombre, normalizar(f.getDescripcion())));
    }
    @com.inventario.audit.Auditable(accion = "MODIFICAR", entidad = "CATEGORIA", detalle = "Actualización de categoría")
    public void actualizar(Long id, CategoriaForm f) {
        Categoria c = buscar(id); String nombre = f.getNombre().trim(); validarNombre(nombre, id);
        c.actualizar(nombre, normalizar(f.getDescripcion()));
    }
    @com.inventario.audit.Auditable(accion = "DESACTIVAR", entidad = "CATEGORIA", detalle = "Desactivación lógica de categoría")
    public void desactivar(Long id) { buscar(id).desactivar(); }
    @com.inventario.audit.Auditable(accion = "REACTIVAR", entidad = "CATEGORIA", detalle = "Reactivación de categoría")
    public void reactivar(Long id) { buscar(id).reactivar(); }
    @Transactional(readOnly = true) public CategoriaForm convertirAForm(Categoria c) {
        CategoriaForm f = new CategoriaForm(); f.setNombre(c.getNombre()); f.setDescripcion(c.getDescripcion()); return f;
    }
    private void validarNombre(String nombre, Long id) {
        boolean existe = id == null ? repo.existsByNombreIgnoreCase(nombre) : repo.existsByNombreIgnoreCaseAndIdNot(nombre, id);
        if (existe) throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
    }
    private String normalizar(String v) { return v == null || v.isBlank() ? null : v.trim(); }
}
