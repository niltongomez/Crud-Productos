package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Repository.DetalleVentaRepository;
import com.example.Sistema_de_venta.Repository.VentaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final String ESTADO_COMPLETADA = "Completada";

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;

    public DashboardServiceImpl(VentaRepository ventaRepository, DetalleVentaRepository detalleVentaRepository) {
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
    }

    @Override
    public double obtenerVentasHoy() {
        LocalDate hoy = LocalDate.now();
        return valorSeguro(ventaRepository.sumTotalByEstadoAndFechaVentaBetween(
                ESTADO_COMPLETADA,
                hoy.atStartOfDay(),
                hoy.atTime(23, 59, 59)
        ));
    }

    @Override
    public double obtenerVentasMesActual() {
        YearMonth actual = YearMonth.now();
        return valorSeguro(ventaRepository.sumTotalByEstadoAndFechaVentaBetween(
                ESTADO_COMPLETADA,
                actual.atDay(1).atStartOfDay(),
                actual.atEndOfMonth().atTime(23, 59, 59)
        ));
    }

    @Override
    public double obtenerTicketPromedioMesActual() {
        YearMonth actual = YearMonth.now();
        LocalDateTime inicio = actual.atDay(1).atStartOfDay();
        LocalDateTime fin = actual.atEndOfMonth().atTime(23, 59, 59);

        double total = valorSeguro(ventaRepository.sumTotalByEstadoAndFechaVentaBetween(ESTADO_COMPLETADA, inicio, fin));
        long cantidad = cantidadSegura(ventaRepository.countByEstadoAndFechaVentaBetween(ESTADO_COMPLETADA, inicio, fin));

        if (cantidad == 0) {
            return 0.0;
        }
        return total / cantidad;
    }

    @Override
    public long obtenerCantidadVentasMesActual() {
        YearMonth actual = YearMonth.now();
        return cantidadSegura(ventaRepository.countByEstadoAndFechaVentaBetween(
                ESTADO_COMPLETADA,
                actual.atDay(1).atStartOfDay(),
                actual.atEndOfMonth().atTime(23, 59, 59)
        ));
    }

    @Override
    public List<String> obtenerEtiquetasUltimos7Dias() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        List<String> etiquetas = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            etiquetas.add(LocalDate.now().minusDays(i).format(formatter));
        }

        return etiquetas;
    }

    @Override
    public List<Double> obtenerValoresUltimos7Dias() {
        LocalDate inicio = LocalDate.now().minusDays(6);
        LocalDate fin = LocalDate.now();

        Map<LocalDate, Double> porDia = new HashMap<>();
        List<Object[]> rows = ventaRepository.obtenerVentasAgrupadasPorDia(
                ESTADO_COMPLETADA,
                inicio.atStartOfDay(),
                fin.atTime(23, 59, 59)
        );

        for (Object[] row : rows) {
            LocalDate fecha = ((Date) row[0]).toLocalDate();
            porDia.put(fecha, numeroADouble(row[1]));
        }

        List<Double> valores = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate fecha = LocalDate.now().minusDays(i);
            valores.add(porDia.getOrDefault(fecha, 0.0));
        }

        return valores;
    }

    @Override
    public List<String> obtenerEtiquetasUltimos6Meses() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "PE"));
        List<String> etiquetas = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            etiquetas.add(YearMonth.now().minusMonths(i).atDay(1).format(formatter));
        }

        return etiquetas;
    }

    @Override
    public List<Double> obtenerValoresUltimos6Meses() {
        YearMonth inicio = YearMonth.now().minusMonths(5);
        YearMonth fin = YearMonth.now();

        Map<String, Double> porMes = new HashMap<>();
        List<Object[]> rows = ventaRepository.obtenerVentasAgrupadasPorMes(
                ESTADO_COMPLETADA,
                inicio.atDay(1).atStartOfDay(),
                fin.atEndOfMonth().atTime(23, 59, 59)
        );

        for (Object[] row : rows) {
            porMes.put(String.valueOf(row[0]), numeroADouble(row[1]));
        }

        List<Double> valores = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            valores.add(porMes.getOrDefault(ym.toString(), 0.0));
        }

        return valores;
    }

    @Override
    public List<String> obtenerTopProductosNombres(int limite) {
        List<Object[]> rows = detalleVentaRepository.obtenerTopProductosVendidos(PageRequest.of(0, Math.max(1, limite)));
        List<String> nombres = new ArrayList<>();

        for (Object[] row : rows) {
            nombres.add(String.valueOf(row[0]));
        }

        return nombres;
    }

    @Override
    public List<Long> obtenerTopProductosCantidades(int limite) {
        List<Object[]> rows = detalleVentaRepository.obtenerTopProductosVendidos(PageRequest.of(0, Math.max(1, limite)));
        List<Long> cantidades = new ArrayList<>();

        for (Object[] row : rows) {
            cantidades.add(numeroALong(row[1]));
        }

        return cantidades;
    }

    private double valorSeguro(Double valor) {
        return valor != null ? valor : 0.0;
    }

    private long cantidadSegura(Long valor) {
        return valor != null ? valor : 0L;
    }

    private double numeroADouble(Object valor) {
        return valor == null ? 0.0 : ((Number) valor).doubleValue();
    }

    private long numeroALong(Object valor) {
        return valor == null ? 0L : ((Number) valor).longValue();
    }
}
