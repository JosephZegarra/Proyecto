package com.alexander.curso.spring.boot.webapp.springboot_web.controller;

import com.alexander.curso.spring.boot.webapp.springboot_web.dto.DashboardDTO;
import com.alexander.curso.spring.boot.webapp.springboot_web.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping
    public String mostrarDashboard(Model model) {
        // Obtener estadísticas del dashboard
        DashboardDTO dashboardData = dashboardService.obtenerEstadisticasDashboard();

        // Pasar datos al modelo para Thymeleaf
        model.addAttribute("totalSocios", dashboardData.getTotalSocios());
        model.addAttribute("sociosActivos", dashboardData.getSociosActivos());
        model.addAttribute("sociosInactivos", dashboardData.getSociosInactivos());
        model.addAttribute("sociosBloqueados", dashboardData.getSociosBloqueados());
        model.addAttribute("topDeudores", dashboardData.getTopDeudores());

        return "Dashboard";
    }
}
