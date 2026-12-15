package com.inventario.controller;

import com.inventario.dto.DevolucionForm;
import com.inventario.model.TipoDevolucion;
import com.inventario.repository.UsuarioRepository;
import com.inventario.service.DevolucionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/devoluciones")
public class DevolucionController {
    private final DevolucionService devoluciones;
    private final UsuarioRepository usuarios;

    public DevolucionController(DevolucionService devoluciones, UsuarioRepository usuarios) {
        this.devoluciones = devoluciones;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("devoluciones", devoluciones.listar());
        return "devoluciones/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(model, new DevolucionForm());
        return "devoluciones/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") DevolucionForm form, BindingResult result,
            Model model, RedirectAttributes flash, Authentication authentication) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "devoluciones/formulario";
        }
        try {
            validarPermiso(form.getTipo(), authentication);
            var devolucion = devoluciones.crear(form.getTipo(), form.getOperacionId(), form.getDetalleId(), form.getCantidad(), form.getMotivo());
            flash.addFlashAttribute("mensaje", "Devolución creada como borrador. El inventario todavía no fue modificado.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/devoluciones/" + devolucion.getId();
        } catch (IllegalArgumentException ex) {
            result.reject("devolucion.error", ex.getMessage());
            prepararFormulario(model, form);
            return "devoluciones/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("devolucion", devoluciones.buscar(id));
        return "devoluciones/detalle";
    }

    @PostMapping("/{id}/procesar")
    public String procesar(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {
        try {
            var existente = devoluciones.buscar(id);
            validarPermiso(existente.getTipo(), authentication);
            var usuario = authentication == null ? null : usuarios.findByEmail(authentication.getName()).orElse(null);
            devoluciones.procesar(id, usuario);
            flash.addFlashAttribute("mensaje", "Devolución procesada. El inventario y el historial de movimientos fueron actualizados.");
            flash.addFlashAttribute("tipoMensaje", "success");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/devoluciones/" + id;
    }

    private void validarPermiso(TipoDevolucion tipo, Authentication authentication) {
        boolean admin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        boolean autorizado = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(tipo == TipoDevolucion.CLIENTE ? "ROLE_VENDEDOR" : "ROLE_COMPRAS"));
        if (!admin && !autorizado) {
            throw new IllegalArgumentException(tipo == TipoDevolucion.CLIENTE
                    ? "Solo VENDEDOR o ADMINISTRADOR puede gestionar devoluciones de clientes."
                    : "Solo COMPRAS o ADMINISTRADOR puede gestionar devoluciones a proveedores.");
        }
    }

    private void prepararFormulario(Model model, DevolucionForm form) {
        model.addAttribute("form", form);
        model.addAttribute("tipos", TipoDevolucion.values());
        model.addAttribute("ventas", devoluciones.ventasDisponibles());
        model.addAttribute("compras", devoluciones.comprasDisponibles());
        model.addAttribute("lineasVentas", devoluciones.ventasDisponibles().stream().flatMap(v -> v.getDetalles().stream().filter(d -> d.getId() != null)).toList());
        model.addAttribute("lineasCompras", devoluciones.comprasDisponibles().stream().flatMap(c -> c.getDetalles().stream().filter(d -> d.getId() != null)).toList());
    }
}
