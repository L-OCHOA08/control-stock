package com.inventario.audit;

import com.inventario.model.AuditoriaEvento;
import com.inventario.service.AuditoriaService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(10)
public class AuditoriaAspect {
    private final AuditoriaService auditoria;
    public AuditoriaAspect(AuditoriaService auditoria) { this.auditoria = auditoria; }

    @Around("@annotation(auditable)")
    public Object registrarOperacion(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        Object resultado = joinPoint.proceed();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usuario = auth == null || !auth.isAuthenticated() ? "SISTEMA" : auth.getName();
        String referencia = obtenerReferencia(resultado, joinPoint.getArgs());
        String detalle = auditable.detalle().isBlank() ? "Operación completada correctamente" : auditable.detalle();
        auditoria.registrar(new AuditoriaEvento(usuario, auditable.accion(), auditable.entidad(), referencia, detalle));
        return resultado;
    }

    private String obtenerReferencia(Object resultado, Object[] args) {
        if (resultado != null) {
            try { Object id = resultado.getClass().getMethod("getId").invoke(resultado); if (id != null) return String.valueOf(id); }
            catch (ReflectiveOperationException ignored) { }
        }
        for (Object arg : args) if (arg instanceof Long id) return String.valueOf(id);
        return null;
    }
}
