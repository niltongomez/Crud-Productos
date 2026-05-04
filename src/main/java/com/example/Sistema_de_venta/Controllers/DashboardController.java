package com.example.Sistema_de_venta.Controllers;

import com.example.Sistema_de_venta.Service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR','ALMACENERO')")
    public String verDashboard(Model model) {
        model.addAttribute("ventasHoy", dashboardService.obtenerVentasHoy());
        model.addAttribute("ventasMes", dashboardService.obtenerVentasMesActual());
        model.addAttribute("ticketPromedio", dashboardService.obtenerTicketPromedioMesActual());
        model.addAttribute("cantidadVentasMes", dashboardService.obtenerCantidadVentasMesActual());

        model.addAttribute("etiquetasDias", dashboardService.obtenerEtiquetasUltimos7Dias());
        model.addAttribute("valoresDias", dashboardService.obtenerValoresUltimos7Dias());

        model.addAttribute("etiquetasMeses", dashboardService.obtenerEtiquetasUltimos6Meses());
        model.addAttribute("valoresMeses", dashboardService.obtenerValoresUltimos6Meses());

        model.addAttribute("topProductosNombres", dashboardService.obtenerTopProductosNombres(5));
        model.addAttribute("topProductosCantidades", dashboardService.obtenerTopProductosCantidades(5));

        return "admin/dashboard";
    }
}
