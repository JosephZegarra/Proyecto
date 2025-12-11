package com.alexander.curso.spring.boot.webapp.springboot_web.service;

import com.alexander.curso.spring.boot.webapp.springboot_web.dto.DashboardDTO;

public interface DashboardService {

    /**
     * Obtiene todas las estadísticas necesarias para el dashboard
     * 
     * @return DashboardDTO con todas las métricas
     */
    DashboardDTO obtenerEstadisticasDashboard();
}
