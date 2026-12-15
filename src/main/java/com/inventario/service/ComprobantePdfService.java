package com.inventario.service;

import com.inventario.model.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class ComprobantePdfService {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color OSCURO = new Color(35, 48, 65);
    private static final Color CLARO = new Color(238, 242, 247);

    @Value("${app.comprobantes.empresa:Mi empresa}")
    private String empresa;

    public byte[] compra(Compra compra) {
        return generar(document -> {
            encabezado(document, "COMPROBANTE INTERNO DE COMPRA", "COMPRA-" + formatoId(compra.getId()));
            datos(document, new String[][]{
                {"Proveedor", seguro(compra.getProveedor().getRazonSocial()), "CUIT", seguro(compra.getProveedor().getCuit())},
                {"Depósito de destino", seguro(compra.getDeposito().getNombre()), "Estado", compra.getEstado().name()},
                {"Fecha de creación", fecha(compra.getCreada()), "Fecha de recepción", fecha(compra.getRecibida())},
                {"Comprobante proveedor", seguro(compra.getNumeroComprobante()), "", ""}
            });
            titulo(document, "Detalle de productos");
            PdfPTable tabla = tablaLineas();
            celdaCabecera(tabla, "SKU"); celdaCabecera(tabla, "Producto"); celdaCabecera(tabla, "Cantidad");
            celdaCabecera(tabla, "Costo unitario"); celdaCabecera(tabla, "Subtotal");
            for (CompraDetalle item : compra.getDetalles()) {
                celda(tabla, seguro(item.getProducto().getSku()));
                celda(tabla, seguro(item.getProducto().getDescripcion()));
                celdaDerecha(tabla, cantidad(item.getCantidad()));
                celdaDerecha(tabla, moneda(item.getCostoUnitario()));
                celdaDerecha(tabla, moneda(item.getSubtotal()));
            }
            document.add(tabla);
            total(document, compra.getTotal());
            observacion(document, compra.getObservacion());
            nota(document, "Documento interno de control de compras. No constituye factura ni comprobante fiscal.");
        });
    }

    public byte[] venta(Venta venta) {
        return generar(document -> {
            encabezado(document, "COMPROBANTE INTERNO DE VENTA", "VENTA-" + formatoId(venta.getId()));
            datos(document, new String[][]{
                {"Depósito de salida", seguro(venta.getDeposito().getNombre()), "Estado", venta.getEstado().name()},
                {"Fecha de creación", fecha(venta.getCreada()), "Fecha de confirmación", fecha(venta.getConfirmada())},
                {"Vendedor", venta.getVendedor() == null ? "—" : seguro(venta.getVendedor().getNombre()), "Comprobante", seguro(venta.getNumeroComprobante())}
            });
            titulo(document, "Detalle de productos");
            PdfPTable tabla = tablaLineas();
            celdaCabecera(tabla, "SKU"); celdaCabecera(tabla, "Producto"); celdaCabecera(tabla, "Cantidad");
            celdaCabecera(tabla, "Precio unitario"); celdaCabecera(tabla, "Subtotal");
            for (VentaDetalle item : venta.getDetalles()) {
                celda(tabla, seguro(item.getProducto().getSku()));
                celda(tabla, seguro(item.getProducto().getDescripcion()));
                celdaDerecha(tabla, cantidad(item.getCantidad()));
                celdaDerecha(tabla, moneda(item.getPrecioUnitario()));
                celdaDerecha(tabla, moneda(item.getSubtotal()));
            }
            document.add(tabla);
            total(document, venta.getTotal());
            observacion(document, venta.getObservacion());
            nota(document, "Documento interno de control de ventas. No constituye factura ni comprobante fiscal autorizado por ARCA.");
        });
    }

    private byte[] generar(Contenido contenido) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 42, 42, 42, 48);
            PdfWriter.getInstance(document, salida);
            document.open();
            contenido.escribir(document);
            document.close();
            return salida.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el comprobante PDF.", ex);
        }
    }

    private void encabezado(Document doc, String titulo, String numero) throws DocumentException {
        Paragraph marca = new Paragraph(seguro(empresa), new Font(Font.HELVETICA, 17, Font.BOLD, OSCURO));
        marca.setSpacingAfter(3); doc.add(marca);
        Paragraph subtitulo = new Paragraph(titulo, new Font(Font.HELVETICA, 11, Font.BOLD, Color.DARK_GRAY));
        subtitulo.setSpacingAfter(3); doc.add(subtitulo);
        Paragraph codigo = new Paragraph("N.º interno: " + numero, new Font(Font.HELVETICA, 9, Font.NORMAL, Color.GRAY));
        codigo.setSpacingAfter(14); doc.add(codigo);
    }

    private void datos(Document doc, String[][] filas) throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[]{1.15f, 2.1f, 1.15f, 2.1f});
        tabla.setWidthPercentage(100); tabla.setSpacingAfter(16);
        for (String[] fila : filas) {
            for (int i=0;i<4;i++) {
                PdfPCell c = new PdfPCell(new Phrase(fila[i] == null ? "" : fila[i], new Font(Font.HELVETICA, 8, i%2==0 ? Font.BOLD : Font.NORMAL, i%2==0 ? OSCURO : Color.BLACK)));
                c.setPadding(7); c.setBorderColor(new Color(220,225,232));
                if (i%2==0) c.setBackgroundColor(CLARO);
                tabla.addCell(c);
            }
        }
        doc.add(tabla);
    }

    private void titulo(Document doc, String texto) throws DocumentException {
        Paragraph p = new Paragraph(texto, new Font(Font.HELVETICA, 10, Font.BOLD, OSCURO));
        p.setSpacingBefore(2); p.setSpacingAfter(7); doc.add(p);
    }

    private PdfPTable tablaLineas() throws DocumentException {
        PdfPTable t = new PdfPTable(new float[]{1.05f, 3.0f, 1.0f, 1.45f, 1.45f});
        t.setWidthPercentage(100); t.setHeaderRows(1); t.setSplitRows(true); return t;
    }

    private void celdaCabecera(PdfPTable t, String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE)));
        c.setBackgroundColor(OSCURO); c.setPadding(7); t.addCell(c);
    }
    private void celda(PdfPTable t, String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, new Font(Font.HELVETICA, 8)));
        c.setPadding(6); c.setBorderColor(new Color(225,229,235)); t.addCell(c);
    }
    private void celdaDerecha(PdfPTable t, String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, new Font(Font.HELVETICA, 8)));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT); c.setPadding(6); c.setBorderColor(new Color(225,229,235)); t.addCell(c);
    }
    private void total(Document doc, BigDecimal total) throws DocumentException {
        PdfPTable t = new PdfPTable(new float[]{5.8f, 2.15f}); t.setWidthPercentage(100); t.setSpacingBefore(8);
        PdfPCell vacio = new PdfPCell(new Phrase("")); vacio.setBorder(Rectangle.NO_BORDER); t.addCell(vacio);
        PdfPCell importe = new PdfPCell(new Phrase("TOTAL: " + moneda(total), new Font(Font.HELVETICA, 11, Font.BOLD, Color.WHITE)));
        importe.setBackgroundColor(OSCURO); importe.setHorizontalAlignment(Element.ALIGN_RIGHT); importe.setPadding(9); t.addCell(importe); doc.add(t);
    }
    private void observacion(Document doc, String observacion) throws DocumentException {
        if (observacion != null && !observacion.isBlank()) {
            Paragraph p = new Paragraph("Observaciones: " + observacion, new Font(Font.HELVETICA, 8, Font.NORMAL, Color.DARK_GRAY));
            p.setSpacingBefore(14); doc.add(p);
        }
    }
    private void nota(Document doc, String texto) throws DocumentException {
        Paragraph p = new Paragraph(texto, new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY));
        p.setSpacingBefore(24); doc.add(p);
    }
    private String fecha(LocalDateTime valor) { return valor == null ? "—" : FECHA.format(valor); }
    private String seguro(String valor) { return valor == null || valor.isBlank() ? "—" : valor; }
    private String formatoId(Long id) { return String.format(Locale.ROOT, "%06d", id); }
    private String cantidad(BigDecimal valor) {
        DecimalFormat f = new DecimalFormat("#,##0.###", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
        return f.format(valor);
    }
    private String moneda(BigDecimal valor) {
        DecimalFormat f = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
        return "$ " + f.format(valor == null ? BigDecimal.ZERO : valor);
    }
    @FunctionalInterface private interface Contenido { void escribir(Document document) throws Exception; }
}
