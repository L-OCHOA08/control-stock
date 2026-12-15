package com.inventario.controller;

import com.inventario.model.TipoMovimiento;
import com.inventario.repository.DepositoRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.service.ReporteExportacionService;
import com.inventario.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reportes")
public class ReporteController {
    private final ReporteService reportes;
    private final ReporteExportacionService exportaciones;
    private final DepositoRepository depositos;
    private final ProductoRepository productos;

    public ReporteController(ReporteService reportes, ReporteExportacionService exportaciones,
            DepositoRepository depositos, ProductoRepository productos) {
        this.reportes = reportes;
        this.exportaciones = exportaciones;
        this.depositos = depositos;
        this.productos = productos;
    }

    @GetMapping
    public String inventario(@RequestParam(required = false) Long depositoId,
            @RequestParam(defaultValue = "TODOS") String estado, Model model) {
        var filas = reportes.listarInventario(depositoId, estado);
        model.addAttribute("existencias", filas);
        model.addAttribute("depositos", depositos.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("depositoId", depositoId);
        model.addAttribute("estado", estado);
        model.addAttribute("valorInventario", reportes.calcularValorInventario(filas));
        model.addAttribute("titulo", "Reporte de inventario");
        return "reportes/inventario";
    }

    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("existencias", reportes.listarAlertas());
        model.addAttribute("titulo", "Alertas de stock");
        return "reportes/alertas";
    }

    @GetMapping("/movimientos")
    public String movimientos(@RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long depositoId,
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            model.addAttribute("movimientos", List.of());
            model.addAttribute("errorFiltro", "La fecha inicial no puede ser posterior a la fecha final.");
        } else {
            model.addAttribute("movimientos", reportes.buscarMovimientos(productoId, depositoId, tipo, desde, hasta));
        }
        model.addAttribute("productos", productos.buscarActivos(null));
        model.addAttribute("depositos", depositos.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("tiposMovimiento", TipoMovimiento.values());
        model.addAttribute("productoId", productoId);
        model.addAttribute("depositoId", depositoId);
        model.addAttribute("tipoSeleccionado", tipo);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "reportes/movimientos";
    }

    @GetMapping("/exportar/inventario.xlsx")
    public ResponseEntity<byte[]> inventarioExcel(@RequestParam(required = false) Long depositoId,
            @RequestParam(defaultValue = "TODOS") String estado) {
        return archivo(exportaciones.inventarioExcel(depositoId, estado), "reporte-inventario.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @GetMapping("/exportar/inventario.pdf")
    public ResponseEntity<byte[]> inventarioPdf(@RequestParam(required = false) Long depositoId,
            @RequestParam(defaultValue = "TODOS") String estado) {
        return archivo(exportaciones.inventarioPdf(depositoId, estado), "reporte-inventario.pdf", "application/pdf");
    }

    @GetMapping("/exportar/alertas.xlsx")
    public ResponseEntity<byte[]> alertasExcel() {
        return archivo(exportaciones.alertasExcel(), "alertas-stock.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @GetMapping("/exportar/alertas.pdf")
    public ResponseEntity<byte[]> alertasPdf() {
        return archivo(exportaciones.alertasPdf(), "alertas-stock.pdf", "application/pdf");
    }

    @GetMapping("/exportar/movimientos.xlsx")
    public ResponseEntity<byte[]> movimientosExcel(@RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long depositoId, @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        if (fechasInvalidas(desde, hasta)) return ResponseEntity.badRequest().build();
        return archivo(exportaciones.movimientosExcel(productoId, depositoId, tipo, desde, hasta),
                "reporte-movimientos.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @GetMapping("/exportar/movimientos.pdf")
    public ResponseEntity<byte[]> movimientosPdf(@RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long depositoId, @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        if (fechasInvalidas(desde, hasta)) return ResponseEntity.badRequest().build();
        return archivo(exportaciones.movimientosPdf(productoId, depositoId, tipo, desde, hasta),
                "reporte-movimientos.pdf", "application/pdf");
    }

    private boolean fechasInvalidas(LocalDate desde, LocalDate hasta) {
        return desde != null && hasta != null && desde.isAfter(hasta);
    }

    private ResponseEntity<byte[]> archivo(byte[] contenido, String nombre, String tipo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(tipo));
        headers.setContentDisposition(ContentDisposition.attachment().filename(nombre, StandardCharsets.UTF_8).build());
        headers.setContentLength(contenido.length);
        return ResponseEntity.ok().headers(headers).body(contenido);
    }
}
