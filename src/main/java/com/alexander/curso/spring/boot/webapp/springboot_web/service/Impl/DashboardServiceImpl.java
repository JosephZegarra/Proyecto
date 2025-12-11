package com.alexander.curso.spring.boot.webapp.springboot_web.service.Impl;

import com.alexander.curso.spring.boot.webapp.springboot_web.dto.DashboardDTO;
import com.alexander.curso.spring.boot.webapp.springboot_web.repository.DeudaRepository;
import com.alexander.curso.spring.boot.webapp.springboot_web.repository.SocioAsistenciaRepository;
import com.alexander.curso.spring.boot.webapp.springboot_web.repository.SocioRepository;
import com.alexander.curso.spring.boot.webapp.springboot_web.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private DeudaRepository deudaRepository;

    @Autowired
    private SocioAsistenciaRepository socioAsistenciaRepository;

    @Override
    public DashboardDTO obtenerEstadisticasDashboard() {
        DashboardDTO dashboard = new DashboardDTO();

        // ===== 1. SOCIO STATISTICS (Existing) =====
        dashboard.setTotalSocios(socioRepository.count());
        dashboard.setSociosActivos(socioRepository.countByEstado("Activo"));
        dashboard.setSociosInactivos(socioRepository.countByEstado("Inactivo"));
        dashboard.setSociosBloqueados(socioRepository.countByCuentaBloqueada(true));

        // ===== 2. KPI METRICS (Current Month) =====
        // Total asistencias (estado = "Presente")
        Long asistencias = socioAsistenciaRepository.countByEstadoCurrentMonth("Presente");
        dashboard.setTotalAsistenciasMes(asistencias != null ? asistencias : 0L);

        // Total ausencias justificadas
        Long ausenciasJust = socioAsistenciaRepository.countByEstadoCurrentMonth("Ausencia Justificada");
        dashboard.setTotalAusenciasJustificadas(ausenciasJust != null ? ausenciasJust : 0L);

        // Total ausencias injustificadas
        Long ausenciasInjust = socioAsistenciaRepository.countByEstadoCurrentMonth("Ausencia Injustificada");
        dashboard.setTotalAusenciasInjustificadas(ausenciasInjust != null ? ausenciasInjust : 0L);

        // Total tardanzas
        Long tardanzas = socioAsistenciaRepository.countTardanzasCurrentMonth();
        dashboard.setTotalTardanzas(tardanzas != null ? tardanzas : 0L);

        // ===== 3. CHART DATA - Tendencia de Asistencia (Last 7 Days) =====
        List<Object[]> tendenciaRaw = socioAsistenciaRepository.findDailyAttendanceLast7Days();
        List<DashboardDTO.DatosTendenciaDTO> tendencia = new ArrayList<>();
        for (Object[] row : tendenciaRaw) {
            // Handle different date types that PostgreSQL might return
            LocalDate fecha;
            if (row[0] instanceof java.sql.Date) {
                fecha = ((java.sql.Date) row[0]).toLocalDate();
            } else if (row[0] instanceof java.util.Date) {
                fecha = new java.sql.Date(((java.util.Date) row[0]).getTime()).toLocalDate();
            } else if (row[0] instanceof LocalDate) {
                fecha = (LocalDate) row[0];
            } else {
                // Skip if we can't convert the date
                continue;
            }
            Long cantidad = ((Number) row[1]).longValue();
            tendencia.add(new DashboardDTO.DatosTendenciaDTO(fecha, cantidad));
        }
        dashboard.setTendenciaAsistencia(tendencia);

        // ===== 4. CHART DATA - Asistencia por Rubro =====
        List<Object[]> rubroRaw = socioAsistenciaRepository.countAttendanceByRubro();
        List<DashboardDTO.DatosRubroDTO> rubros = new ArrayList<>();
        for (Object[] row : rubroRaw) {
            String rubro = (String) row[0];
            Long cantidad = ((Number) row[1]).longValue();
            rubros.add(new DashboardDTO.DatosRubroDTO(rubro, cantidad));
        }
        dashboard.setAsistenciaPorRubro(rubros);

        // ===== 5. TOP 10 DEUDORES (Existing) =====
        List<Object[]> topDeudoresRaw = deudaRepository.findTop10Deudores();
        List<DashboardDTO.DeudorDTO> topDeudores = new ArrayList<>();

        for (Object[] row : topDeudoresRaw) {
            DashboardDTO.DeudorDTO deudor = new DashboardDTO.DeudorDTO();
            deudor.setIdsocio((Integer) row[0]);
            deudor.setNombreCompleto((String) row[1]);
            deudor.setTotalDeuda((BigDecimal) row[2]);
            deudor.setTipoDeuda((String) row[3]);
            deudor.setRubro((String) row[4]);
            topDeudores.add(deudor);
        }
        dashboard.setTopDeudores(topDeudores);

        // ===== 6. ALERTS - Socios at Absence Limit (>= 3) =====
        List<Object[]> sociosAlertaRaw = socioAsistenciaRepository.findSociosWithHighAbsences(3);
        List<DashboardDTO.SocioAlertaDTO> sociosAlerta = new ArrayList<>();
        for (Object[] row : sociosAlertaRaw) {
            String nombreCompleto = (String) row[0];
            Long totalAusencias = ((Number) row[1]).longValue();
            sociosAlerta.add(new DashboardDTO.SocioAlertaDTO(nombreCompleto, totalAusencias));
        }
        dashboard.setSociosLimiteAusencias(sociosAlerta);

        // ===== 7. ALERTS - Pending Justifications =====
        Long pendientes = socioAsistenciaRepository.countPendingJustifications();
        dashboard.setJustificacionesPendientes(pendientes != null ? pendientes : 0L);

        // ===== 8. TOP PERFORMERS - Best Attendee by Category =====
        List<Object[]> mejoresRaw = socioAsistenciaRepository.findBestAttendeeByCategory();
        List<DashboardDTO.MejorSocioDTO> mejores = new ArrayList<>();
        for (Object[] row : mejoresRaw) {
            String nombreCompleto = (String) row[0];
            String categoria = (String) row[1];
            Double porcentaje = ((Number) row[2]).doubleValue();
            mejores.add(new DashboardDTO.MejorSocioDTO(nombreCompleto, categoria, porcentaje));
        }
        dashboard.setMejoresPorCategoria(mejores);

        return dashboard;
    }
}
