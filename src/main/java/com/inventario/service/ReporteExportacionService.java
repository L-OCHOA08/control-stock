package com.inventario.service;

import com.inventario.model.Existencia;
import com.inventario.model.MovimientoStock;
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReporteExportacionService {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color OSCURO = new Color(35, 48, 65);
    private final ReporteService reportes;

    public ReporteExportacionService(ReporteService reportes) {
        this.reportes = reportes;
    }

    public byte[] inventarioExcel(Long depositoId, String estado) {
        List<Existencia> filas = reportes.listarInventario(depositoId, estado);
        return excel("Reporte de inventario", new String[]{"SKU", "Producto", "Depósito", "Stock actual", "Stock mínimo", "Costo unitario", "Valor del stock", "Estado"}, sheet -> {
            for (Existencia e : filas) {
                Row r = sheet.createRow(sheet.getLastRowNum() + 1);
                String estadoStock = estadoStock(e);
                texto(r, 0, e.getProducto().getSku()); texto(r, 1, e.getProducto().getDescripcion());
                texto(r, 2, e.getDeposito().getNombre()); numero(r, 3, e.getCantidad()); numero(r, 4, e.getStockMinimo());
                numero(r, 5, e.getProducto().getCosto()); numero(r, 6, e.getProducto().getCosto().multiply(e.getCantidad())); texto(r, 7, estadoStock);
            }
            Row total = sheet.createRow(sheet.getLastRowNum() + 1); texto(total, 5, "Valor total");
            numero(total, 6, reportes.calcularValorInventario(filas));
        });
    }

    public byte[] alertasExcel() {
        List<Existencia> filas = reportes.listarAlertas();
        return excel("Alertas de stock", new String[]{"SKU", "Producto", "Depósito", "Stock actual", "Stock mínimo", "Alerta"}, sheet -> {
            for (Existencia e : filas) {
                Row r = sheet.createRow(sheet.getLastRowNum() + 1);
                texto(r, 0, e.getProducto().getSku()); texto(r, 1, e.getProducto().getDescripcion()); texto(r, 2, e.getDeposito().getNombre());
                numero(r, 3, e.getCantidad()); numero(r, 4, e.getStockMinimo()); texto(r, 5, e.getCantidad().signum() <= 0 ? "SIN STOCK" : "REPOSICIÓN NECESARIA");
            }
        });
    }

    public byte[] movimientosExcel(Long productoId, Long depositoId, com.inventario.model.TipoMovimiento tipo,
                                   java.time.LocalDate desde, java.time.LocalDate hasta) {
        List<MovimientoStock> filas = reportes.buscarMovimientos(productoId, depositoId, tipo, desde, hasta);
        return excel("Historial de movimientos", new String[]{"Fecha", "SKU", "Producto", "Depósito", "Tipo", "Cantidad", "Stock resultante", "Referencia", "Usuario"}, sheet -> {
            for (MovimientoStock m : filas) {
                Row r = sheet.createRow(sheet.getLastRowNum() + 1);
                texto(r, 0, fecha(m.getFecha())); texto(r, 1, m.getProducto().getSku()); texto(r, 2, m.getProducto().getDescripcion());
                texto(r, 3, m.getDeposito().getNombre()); texto(r, 4, m.getTipo().name()); numero(r, 5, m.getCantidad());
                numero(r, 6, m.getExistenciaResultante()); texto(r, 7, seguro(m.getReferencia()));
                texto(r, 8, m.getUsuario() == null ? "Sistema" : m.getUsuario().getNombre());
            }
        });
    }

    public byte[] inventarioPdf(Long depositoId, String estado) {
        List<Existencia> filas = reportes.listarInventario(depositoId, estado);
        return pdf("REPORTE DE INVENTARIO", new String[]{"SKU", "Producto", "Depósito", "Stock", "Mínimo", "Costo", "Valor", "Estado"}, filas.size(), table -> {
            for (Existencia e : filas) {
                celda(table, e.getProducto().getSku()); celda(table, e.getProducto().getDescripcion()); celda(table, e.getDeposito().getNombre());
                celda(table, e.getCantidad().toPlainString()); celda(table, e.getStockMinimo().toPlainString()); celda(table, moneda(e.getProducto().getCosto()));
                celda(table, moneda(e.getProducto().getCosto().multiply(e.getCantidad()))); celda(table, estadoStock(e));
            }
        }, "Filtro: depósito=" + (depositoId == null ? "Todos" : depositoId) + " | estado=" + seguro(estado)
                + " | Valor total: " + moneda(reportes.calcularValorInventario(filas)));
    }

    public byte[] alertasPdf() {
        List<Existencia> filas = reportes.listarAlertas();
        return pdf("ALERTAS DE STOCK", new String[]{"SKU", "Producto", "Depósito", "Stock actual", "Stock mínimo", "Alerta"}, filas.size(), table -> {
            for (Existencia e : filas) {
                celda(table, e.getProducto().getSku()); celda(table, e.getProducto().getDescripcion()); celda(table, e.getDeposito().getNombre());
                celda(table, e.getCantidad().toPlainString()); celda(table, e.getStockMinimo().toPlainString());
                celda(table, e.getCantidad().signum() <= 0 ? "SIN STOCK" : "REPOSICIÓN NECESARIA");
            }
        }, "Productos que alcanzaron o están por debajo del stock mínimo.");
    }

    public byte[] movimientosPdf(Long productoId, Long depositoId, com.inventario.model.TipoMovimiento tipo,
                                 java.time.LocalDate desde, java.time.LocalDate hasta) {
        List<MovimientoStock> filas = reportes.buscarMovimientos(productoId, depositoId, tipo, desde, hasta);
        return pdf("HISTORIAL DE MOVIMIENTOS", new String[]{"Fecha", "SKU", "Producto", "Depósito", "Tipo", "Cantidad", "Stock", "Referencia", "Usuario"}, filas.size(), table -> {
            for (MovimientoStock m : filas) {
                celda(table, fecha(m.getFecha())); celda(table, m.getProducto().getSku()); celda(table, m.getProducto().getDescripcion());
                celda(table, m.getDeposito().getNombre()); celda(table, m.getTipo().name()); celda(table, m.getCantidad().toPlainString());
                celda(table, m.getExistenciaResultante().toPlainString()); celda(table, seguro(m.getReferencia()));
                celda(table, m.getUsuario() == null ? "Sistema" : m.getUsuario().getNombre());
            }
        }, "Filtros: producto=" + (productoId == null ? "Todos" : productoId) + " | depósito=" + (depositoId == null ? "Todos" : depositoId)
                + " | tipo=" + (tipo == null ? "Todos" : tipo) + " | desde=" + seguro(desde == null ? null : desde.toString())
                + " | hasta=" + seguro(hasta == null ? null : hasta.toString()));
    }

    private byte[] excel(String nombre, String[] columnas, FilasExcel filas) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet(nombre);
            org.apache.poi.ss.usermodel.Font headerFont = wb.createFont(); headerFont.setBold(true); headerFont.setColor(IndexedColors.WHITE.getIndex());
            CellStyle header = wb.createCellStyle(); header.setFont(headerFont); header.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex()); header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            header.setBorderBottom(BorderStyle.THIN);
            Row head = sheet.createRow(0);
            for (int i = 0; i < columnas.length; i++) { Cell c = head.createCell(i); c.setCellValue(columnas[i]); c.setCellStyle(header); }
            filas.escribir(sheet);
            sheet.createFreezePane(0, 1); sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, Math.max(0, sheet.getLastRowNum()), 0, columnas.length - 1));
            for (int i = 0; i < columnas.length; i++) sheet.autoSizeColumn(i);
            wb.write(out); return out.toByteArray();
        } catch (Exception ex) { throw new IllegalStateException("No se pudo generar el Excel del reporte.", ex); }
    }

    private byte[] pdf(String titulo, String[] columnas, int cantidad, FilasPdf filas, String resumen) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 24, 24, 28, 28); PdfWriter.getInstance(doc, out); doc.open();
            Paragraph title = new Paragraph(titulo, new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 15, com.lowagie.text.Font.BOLD, OSCURO)); title.setSpacingAfter(5); doc.add(title);
            Paragraph meta = new Paragraph("Generado: " + fecha(LocalDateTime.now()) + " | Registros: " + cantidad, new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 8, com.lowagie.text.Font.NORMAL, Color.GRAY)); meta.setSpacingAfter(5); doc.add(meta);
            Paragraph info = new Paragraph(resumen, new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 8)); info.setSpacingAfter(12); doc.add(info);
            PdfPTable table = new PdfPTable(columnas.length); table.setWidthPercentage(100); table.setHeaderRows(1); table.setSplitRows(true);
            for (String col : columnas) { PdfPCell c = new PdfPCell(new Phrase(col, new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 7, com.lowagie.text.Font.BOLD, Color.WHITE))); c.setBackgroundColor(OSCURO); c.setPadding(5); table.addCell(c); }
            filas.escribir(table);
            if (cantidad == 0) { PdfPCell vacio = new PdfPCell(new Phrase("No hay registros para los filtros seleccionados.", new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 8))); vacio.setColspan(columnas.length); vacio.setPadding(8); table.addCell(vacio); }
            doc.add(table); doc.close(); return out.toByteArray();
        } catch (Exception ex) { throw new IllegalStateException("No se pudo generar el PDF del reporte.", ex); }
    }

    private void celda(PdfPTable t, String valor) { PdfPCell c = new PdfPCell(new Phrase(seguro(valor), new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 7))); c.setPadding(4); c.setBorderColor(new Color(225,229,235)); t.addCell(c); }
    private void texto(Row r, int col, String valor) { r.createCell(col).setCellValue(seguro(valor)); }
    private void numero(Row r, int col, BigDecimal valor) { r.createCell(col).setCellValue(valor == null ? 0 : valor.doubleValue()); }
    private String estadoStock(Existencia e) { if (e.getCantidad().signum() <= 0) return "Sin stock"; if (e.getCantidad().compareTo(e.getStockMinimo()) <= 0) return "Stock bajo"; return "Normal"; }
    private String moneda(BigDecimal n) { return "$ " + (n == null ? "0.00" : n.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()); }
    private String fecha(LocalDateTime f) { return f == null ? "—" : FECHA.format(f); }
    private String seguro(String s) { return s == null || s.isBlank() ? "—" : s; }
    @FunctionalInterface private interface FilasExcel { void escribir(Sheet sheet) throws Exception; }
    @FunctionalInterface private interface FilasPdf { void escribir(PdfPTable table) throws Exception; }
}
