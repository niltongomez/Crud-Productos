package com.example.Sistema_de_venta.Service;

import java.util.List;

public interface DashboardService {
    double obtenerVentasHoy();
    double obtenerVentasMesActual();
    double obtenerTicketPromedioMesActual();
    long obtenerCantidadVentasMesActual();

    List<String> obtenerEtiquetasUltimos7Dias();
    List<Double> obtenerValoresUltimos7Dias();

    List<String> obtenerEtiquetasUltimos6Meses();
    List<Double> obtenerValoresUltimos6Meses();

    List<String> obtenerTopProductosNombres(int limite);
    List<Long> obtenerTopProductosCantidades(int limite);
}
