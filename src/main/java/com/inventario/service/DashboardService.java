package com.inventario.service;

import com.inventario.dto.DashboardMes;
import com.inventario.dto.DashboardResumen;
import com.inventario.model.*;
import com.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DashboardService {
    private final VentaRepository ventas;
    private final CompraRepository compras;
    private final GastoRepository gastos;
    private final CuentaCorrienteMovimientoRepository movimientosClientes;
    private final CuentaPagarMovimientoRepository movimientosProveedores;
    private final CajaService caja;
    private final ReporteService reportes;

    public DashboardService(VentaRepository ventas, CompraRepository compras, GastoRepository gastos,
            CuentaCorrienteMovimientoRepository movimientosClientes,
            CuentaPagarMovimientoRepository movimientosProveedores,
            CajaService caja, ReporteService reportes) {
        this.ventas=ventas; this.compras=compras; this.gastos=gastos;
        this.movimientosClientes=movimientosClientes; this.movimientosProveedores=movimientosProveedores;
        this.caja=caja; this.reportes=reportes;
    }

    @Transactional(readOnly = true)
    public DashboardResumen resumen(LocalDate desde, LocalDate hasta, String usuario) {
        validarFechas(desde, hasta);
        LocalDateTime inicio=desde.atStartOfDay();
        LocalDateTime fin=hasta.atTime(LocalTime.MAX);
        BigDecimal totalVentas=ventas.totalConfirmadoEntre(EstadoVenta.CONFIRMADA,inicio,fin);
        long cantidadVentas=ventas.countByEstadoAndConfirmadaBetween(EstadoVenta.CONFIRMADA,inicio,fin);
        BigDecimal totalCompras=compras.totalRecibidoEntre(EstadoCompra.RECIBIDA,inicio,fin);
        long cantidadCompras=compras.countByEstadoAndRecibidaBetween(EstadoCompra.RECIBIDA,inicio,fin);
        BigDecimal totalGastos=gastos.totalEntre(desde,hasta);
        long cantidadGastos=gastos.cantidadEntre(desde,hasta);
        BigDecimal deudaClientes=movimientosClientes.saldoGlobal(TipoCuentaMovimiento.CARGO);
        BigDecimal deudaProveedores=movimientosProveedores.saldoGlobal(TipoCuentaMovimiento.CARGO);
        BigDecimal saldoCaja=caja.cajaAbierta(usuario)
                .map(s -> caja.saldoEsperado(s.getId())).orElse(BigDecimal.ZERO);
        BigDecimal resultado=totalVentas.subtract(totalCompras).subtract(totalGastos);
        return new DashboardResumen(totalVentas,cantidadVentas,totalCompras,cantidadCompras,
                totalGastos,cantidadGastos,deudaClientes,deudaProveedores,resultado,saldoCaja);
    }

    @Transactional(readOnly = true)
    public List<DashboardMes> evolucionSeisMeses(LocalDate referencia) {
        YearMonth actual=YearMonth.from(referencia);
        List<YearMonth> meses=new ArrayList<>();
        List<BigDecimal> valoresVentas=new ArrayList<>(), valoresGastos=new ArrayList<>();
        BigDecimal maximo=BigDecimal.ZERO;
        for(int i=5;i>=0;i--){
            YearMonth mes=actual.minusMonths(i);
            LocalDate desde=mes.atDay(1), hasta=mes.atEndOfMonth();
            BigDecimal v=ventas.totalConfirmadoEntre(EstadoVenta.CONFIRMADA,desde.atStartOfDay(),hasta.atTime(LocalTime.MAX));
            BigDecimal g=gastos.totalEntre(desde,hasta);
            meses.add(mes); valoresVentas.add(v); valoresGastos.add(g);
            if(v.compareTo(maximo)>0)maximo=v;
            if(g.compareTo(maximo)>0)maximo=g;
        }
        DateTimeFormatter formato=DateTimeFormatter.ofPattern("MMM",new Locale("es","AR"));
        List<DashboardMes> resultado=new ArrayList<>();
        for(int i=0;i<meses.size();i++){
            BigDecimal v=valoresVentas.get(i),g=valoresGastos.get(i);
            resultado.add(new DashboardMes(meses.get(i).format(formato).toUpperCase(new Locale("es","AR")),
                    v,g,porcentaje(v,maximo),porcentaje(g,maximo)));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public com.inventario.dto.ResumenInventario resumenInventario() {
        return reportes.obtenerResumen();
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> ultimosMovimientos() {
        return reportes.ultimosMovimientos();
    }

    private int porcentaje(BigDecimal valor,BigDecimal maximo){
        if(maximo.signum()<=0)return 0;
        return valor.multiply(BigDecimal.valueOf(100)).divide(maximo,0,RoundingMode.HALF_UP).intValue();
    }

    private void validarFechas(LocalDate desde,LocalDate hasta){
        if(desde==null||hasta==null)throw new IllegalArgumentException("Seleccioná ambas fechas para consultar el panel.");
        if(desde.isAfter(hasta))throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta.");
    }
}
