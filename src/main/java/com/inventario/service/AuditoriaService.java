package com.inventario.service;

import com.inventario.model.AuditoriaEvento;
import com.inventario.repository.AuditoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuditoriaService {
    private final AuditoriaRepository repository;
    public AuditoriaService(AuditoriaRepository repository) { this.repository = repository; }
    @Transactional public void registrar(AuditoriaEvento evento) { repository.save(evento); }
    @Transactional(readOnly = true) public List<AuditoriaEvento> buscar(String usuario, String entidad, String accion,
            java.time.LocalDateTime desde, java.time.LocalDateTime hasta) {
        return repository.buscar(limpiar(usuario), limpiar(entidad), limpiar(accion), desde, hasta);
    }
    private String limpiar(String v) { return v == null || v.isBlank() ? null : v.trim(); }
}
