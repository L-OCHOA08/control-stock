package com.inventario.controller;

import com.inventario.service.AuditoriaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;

@Controller
@RequestMapping("/auditoria")
public class AuditoriaController {
    private final AuditoriaService auditoria;
    public AuditoriaController(AuditoriaService auditoria) { this.auditoria = auditoria; }

    @GetMapping
    public String listar(@RequestParam(required = false) String usuario,
            @RequestParam(required = false) String entidad, @RequestParam(required = false) String accion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta, Model model) {
        boolean fechasInvalidas = desde != null && hasta != null && desde.isAfter(hasta);
        model.addAttribute("eventos", fechasInvalidas ? java.util.List.of() : auditoria.buscar(usuario, entidad, accion,
                desde == null ? null : desde.atStartOfDay(), hasta == null ? null : hasta.plusDays(1).atStartOfDay().minusNanos(1)));
        model.addAttribute("usuario", usuario); model.addAttribute("entidad", entidad); model.addAttribute("accion", accion);
        model.addAttribute("desde", desde); model.addAttribute("hasta", hasta);
        model.addAttribute("fechasInvalidas", fechasInvalidas);
        model.addAttribute("entidades", java.util.List.of("PRODUCTO","CATEGORIA","PROVEEDOR","DEPOSITO","INVENTARIO","COMPRA","VENTA","TRANSFERENCIA","DEVOLUCION","USUARIO","GASTOS","CAJA"));
        model.addAttribute("acciones", java.util.List.of("CREAR","MODIFICAR","DESACTIVAR","REACTIVAR","REGISTRAR_MOVIMIENTO","CREAR_EXISTENCIA","RECIBIR","CONFIRMAR","ENVIAR","PROCESAR","REGISTRAR_GASTO","APERTURAR_CAJA","REGISTRAR_INGRESO_CAJA","REGISTRAR_EGRESO_CAJA","CERRAR_CAJA"));
        return "auditoria/lista";
    }
}
