package com.inventario.controller;

import com.inventario.dto.MovimientoForm;
import com.inventario.repository.DepositoRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.repository.UsuarioRepository;
import com.inventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/movimientos")
public class MovimientoController {
    private final InventarioService inventario;
    private final ProductoRepository productos;
    private final DepositoRepository depositos;
    private final UsuarioRepository usuarios;

    public MovimientoController(InventarioService inventario, ProductoRepository productos,
                                DepositoRepository depositos, UsuarioRepository usuarios) {
        this.inventario = inventario;
        this.productos = productos;
        this.depositos = depositos;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("movimientos", inventario.listarMovimientosRecientes());
        return "movimientos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new MovimientoForm());
        return "movimientos/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") MovimientoForm form,
                        BindingResult result, Model model, Authentication authentication,
                        RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "movimientos/formulario";
        }

        try {
            var usuario = authentication == null ? null : usuarios.findByEmail(authentication.getName()).orElse(null);
            inventario.registrarMovimiento(form.getProductoId(), form.getDepositoId(), form.getTipo(),
                form.getCantidad(), form.getObservacion(), form.getReferencia(), usuario);
            flash.addFlashAttribute("mensaje", "Movimiento registrado y stock actualizado correctamente.");
            flash.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/movimientos";
        } catch (IllegalArgumentException ex) {
            result.reject("movimiento.error", ex.getMessage());
            prepararFormulario(model, form);
            return "movimientos/formulario";
        }
    }

    private void prepararFormulario(Model model, MovimientoForm form) {
        model.addAttribute("form", form);
        model.addAttribute("productos", productos.buscarActivos(null));
        model.addAttribute("depositos", depositos.findByActivoTrueOrderByNombreAsc());
    }
}
