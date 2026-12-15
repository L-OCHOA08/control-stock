package com.inventario.controller;

import com.inventario.service.DashboardService;
import com.inventario.service.CajaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class HomeController {
    private final DashboardService dashboard;
    private final CajaService caja;

    public HomeController(DashboardService dashboard, CajaService caja) {
        this.dashboard=dashboard;
        this.caja=caja;
    }

    @GetMapping("/")
    public String inicio() { return "redirect:/dashboard"; }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta) {
        boolean esAdministrador=tieneRol(authentication,"ROLE_ADMINISTRADOR");
        boolean esCompras=tieneRol(authentication,"ROLE_COMPRAS");
        boolean esVendedor=tieneRol(authentication,"ROLE_VENDEDOR");
        boolean puedeDevolver=esAdministrador||esCompras||esVendedor;
        LocalDate hoy=LocalDate.now();
        if(desde==null && hasta==null){desde=hoy.withDayOfMonth(1);hasta=hoy;}
        model.addAttribute("fechaActual",hoy);
        model.addAttribute("desde",desde);
        model.addAttribute("hasta",hasta);
        model.addAttribute("esAdministrador",esAdministrador);
        model.addAttribute("puedeVerAuditoria",esAdministrador);
        model.addAttribute("esCompras",esCompras);
        model.addAttribute("esVendedor",esVendedor);
        model.addAttribute("puedeVerCaja",esAdministrador||esCompras);
        model.addAttribute("puedeVerClientes",esAdministrador||esVendedor);
        model.addAttribute("puedeDevolver",puedeDevolver);
        model.addAttribute("puedeVerFinanzas",esAdministrador);
        model.addAttribute("puedeVerCompras",esAdministrador||esCompras);
        model.addAttribute("puedeVerVentas",esAdministrador||esVendedor);
        try {
            model.addAttribute("dashboard",dashboard.resumen(desde,hasta,authentication.getName()));
            model.addAttribute("evolucion",dashboard.evolucionSeisMeses(hoy));
            model.addAttribute("resumen",dashboard.resumenInventario());
            model.addAttribute("ultimosMovimientos",dashboard.ultimosMovimientos());
            model.addAttribute("tieneCajaAbierta",caja.cajaAbierta(authentication.getName()).isPresent());
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorDashboard",e.getMessage());
            LocalDate inicio=hoy.withDayOfMonth(1);
            model.addAttribute("desde",inicio);
            model.addAttribute("hasta",hoy);
            model.addAttribute("dashboard",dashboard.resumen(inicio,hoy,authentication.getName()));
            model.addAttribute("evolucion",dashboard.evolucionSeisMeses(hoy));
            model.addAttribute("resumen",dashboard.resumenInventario());
            model.addAttribute("ultimosMovimientos",dashboard.ultimosMovimientos());
            model.addAttribute("tieneCajaAbierta",caja.cajaAbierta(authentication.getName()).isPresent());
        }
        return "dashboard";
    }

    private boolean tieneRol(Authentication authentication,String rol){
        return authentication!=null&&authentication.getAuthorities().stream().anyMatch(a->a.getAuthority().equals(rol));
    }

    @GetMapping("/login")
    public String login() { return "login"; }
}
