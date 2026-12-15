package com.inventario.service;

import com.inventario.model.*;
import com.inventario.repository.*;
import com.inventario.dto.ClienteForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.math.BigDecimal;

@Service
public class ClienteService {
    private final ClienteRepository clientes;
    private final CuentaCorrienteMovimientoRepository movimientos;

    public ClienteService(ClienteRepository c, CuentaCorrienteMovimientoRepository m) {
        clientes = c;
        movimientos = m;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        return clientes.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Cliente buscar(Long id) {
        return clientes.findById(id).orElseThrow(() -> new IllegalArgumentException("El cliente no existe."));
    }

    public ClienteForm formulario(Cliente c) {
        ClienteForm f = new ClienteForm();
        f.setNombre(c.getNombre());
        f.setDocumento(c.getDocumento());
        f.setTelefono(c.getTelefono());
        f.setEmail(c.getEmail());
        f.setDireccion(c.getDireccion());
        return f;
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "CREAR", entidad = "CLIENTE", detalle = "Alta de cliente")
    public Cliente crear(ClienteForm f) {
        validarDocumento(f.getDocumento(), null);
        return clientes.save(new Cliente(f.getNombre(), f.getDocumento(), f.getTelefono(), f.getEmail(), f.getDireccion()));
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "MODIFICAR", entidad = "CLIENTE", detalle = "Modificación de cliente")
    public void actualizar(Long id, ClienteForm f) {
        Cliente c = buscar(id);
        validarDocumento(f.getDocumento(), id);
        c.actualizar(f.getNombre(), f.getDocumento(), f.getTelefono(), f.getEmail(), f.getDireccion());
    }

    private void validarDocumento(String d, Long id) {
        if (d == null || d.isBlank()) return;
        boolean existe = id == null ? clientes.existsByDocumentoIgnoreCase(d) : clientes.existsByDocumentoIgnoreCaseAndIdNot(d, id);
        if (existe) throw new IllegalArgumentException("Ya existe un cliente con ese documento.");
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "DESACTIVAR", entidad = "CLIENTE", detalle = "Desactivación de cliente")
    public void desactivar(Long id) {
        buscar(id).desactivar();
    }

    @Transactional
    @com.inventario.audit.Auditable(accion = "REACTIVAR", entidad = "CLIENTE", detalle = "Reactivación de cliente")
    public void reactivar(Long id) {
        buscar(id).reactivar();
    }

    @Transactional(readOnly = true)
    public BigDecimal saldo(Long id) {
        return movimientos.movimientosCliente(id).stream().map(m -> m.getTipo() == TipoCuentaMovimiento.CARGO ? m.getImporte() : m.getImporte().negate()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public List<CuentaCorrienteMovimiento> movimientos(Long id) {
        buscar(id);
        return movimientos.movimientosCliente(id);
    }
}
