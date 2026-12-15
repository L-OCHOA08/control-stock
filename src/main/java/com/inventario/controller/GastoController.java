package com.inventario.controller;

import com.inventario.dto.GastoForm;
import com.inventario.service.GastoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/gastos")
public class GastoController {
    private final GastoService gastos;
    public GastoController(GastoService gastos) { this.gastos=gastos; }

    @GetMapping
    public String listar(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,
                         @RequestParam(required=false) String categoria, Model model) {
        try {
            model.addAttribute("gastos",gastos.listar(desde,hasta,categoria));
            model.addAttribute("total",gastos.listar(desde,hasta,categoria).stream().map(com.inventario.model.Gasto::getImporte).reduce(BigDecimal.ZERO,BigDecimal::add));
            model.addAttribute("porCategoria",gastos.listar(desde,hasta,categoria).stream().collect(java.util.stream.Collectors.groupingBy(com.inventario.model.Gasto::getCategoria, java.util.LinkedHashMap::new, java.util.stream.Collectors.mapping(com.inventario.model.Gasto::getImporte, java.util.stream.Collectors.reducing(BigDecimal.ZERO,BigDecimal::add)))));
        } catch(IllegalArgumentException ex) {
            model.addAttribute("gastos",List.of()); model.addAttribute("total",BigDecimal.ZERO);
            model.addAttribute("porCategoria",Map.of()); model.addAttribute("error",ex.getMessage());
        }
        model.addAttribute("desde",desde); model.addAttribute("hasta",hasta); model.addAttribute("categoria",categoria); model.addAttribute("categorias",gastos.categorias());
        return "gastos/lista";
    }
    @GetMapping("/nuevo")
    public String nuevo(Model model) { model.addAttribute("form",new GastoForm()); return "gastos/formulario"; }
    @PostMapping
    public String crear(@ModelAttribute("form") GastoForm form, Authentication auth, Model model, RedirectAttributes flash) {
        try {
            var gasto=gastos.crear(form, auth.getName()); flash.addFlashAttribute("mensaje","Gasto registrado correctamente.");
            flash.addFlashAttribute("tipoMensaje","success"); return "redirect:/gastos/"+gasto.getId();
        } catch(IllegalArgumentException ex) { model.addAttribute("error",ex.getMessage()); return "gastos/formulario"; }
    }
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) { model.addAttribute("gasto",gastos.buscar(id)); return "gastos/detalle"; }
}
