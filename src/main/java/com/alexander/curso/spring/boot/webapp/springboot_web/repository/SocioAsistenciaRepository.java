package com.alexander.curso.spring.boot.webapp.springboot_web.repository;

import com.alexander.curso.spring.boot.webapp.springboot_web.entity.SocioAsistenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SocioAsistenciaRepository extends JpaRepository<SocioAsistenciaEntity, Integer> {
    // boolean existsByAsistencia_Idasistencia(Integer idAsistencia);
    boolean existsBySocio_IdsocioAndAsistencia_Idasistencia(Integer idSocio, Integer idAsistencia);

    // Dashboard queries - KPI Metrics for current month (converted to native SQL)
    @Query(value = "SELECT COUNT(sa.idsocioasistencia) " +
            "FROM socioasistencia sa " +
            "JOIN asistencia a ON sa.idasistencia = a.idasistencia " +
            "WHERE sa.estado = :estado " +
            "AND EXTRACT(MONTH FROM a.fecha) = EXTRACT(MONTH FROM CURRENT_DATE) " +
            "AND EXTRACT(YEAR FROM a.fecha) = EXTRACT(YEAR FROM CURRENT_DATE)", nativeQuery = true)
    Long countByEstadoCurrentMonth(@Param("estado") String estado);

    @Query(value = "SELECT COUNT(sa.idsocioasistencia) " +
            "FROM socioasistencia sa " +
            "JOIN asistencia a ON sa.idasistencia = a.idasistencia " +
            "WHERE sa.puntualidad = 'Tarde' " +
            "AND EXTRACT(MONTH FROM a.fecha) = EXTRACT(MONTH FROM CURRENT_DATE) " +
            "AND EXTRACT(YEAR FROM a.fecha) = EXTRACT(YEAR FROM CURRENT_DATE)", nativeQuery = true)
    Long countTardanzasCurrentMonth();

    // Count pending justifications
    @Query(value = "SELECT COUNT(sa.idsocioasistencia) FROM socioasistencia sa WHERE sa.estado = 'Pendiente de Justificación'", nativeQuery = true)
    Long countPendingJustifications();

    // Daily attendance for last 7 days (for chart)
    @Query(value = "SELECT DATE(a.fecha) as fecha, COUNT(sa.idsocioasistencia) as cantidad " +
            "FROM socioasistencia sa " +
            "JOIN asistencia a ON sa.idasistencia = a.idasistencia " +
            "WHERE sa.estado = 'Presente' " +
            "AND a.fecha >= CURRENT_DATE - INTERVAL '7 days' " +
            "GROUP BY DATE(a.fecha) " +
            "ORDER BY fecha", nativeQuery = true)
    List<Object[]> findDailyAttendanceLast7Days();

    // Attendance count by rubro/category (for chart)
    @Query(value = "SELECT s.tipo as rubro, COUNT(sa.idsocioasistencia) as cantidad " +
            "FROM socioasistencia sa " +
            "JOIN socios s ON sa.idsocio = s.idsocio " +
            "JOIN asistencia a ON sa.idasistencia = a.idasistencia " +
            "WHERE sa.estado = 'Presente' " +
            "AND EXTRACT(MONTH FROM a.fecha) = EXTRACT(MONTH FROM CURRENT_DATE) " +
            "AND EXTRACT(YEAR FROM a.fecha) = EXTRACT(YEAR FROM CURRENT_DATE) " +
            "GROUP BY s.tipo " +
            "ORDER BY cantidad DESC", nativeQuery = true)
    List<Object[]> countAttendanceByRubro();

    // Members with high absences (>= threshold)
    @Query(value = "SELECT CONCAT(s.nombresocio, ' ', s.apellidopaternosocio, ' ', COALESCE(s.apellidomaternosocio, '')) as nombreCompleto, "
            +
            "COUNT(sa.idsocioasistencia) as totalAusencias " +
            "FROM socioasistencia sa " +
            "JOIN socios s ON sa.idsocio = s.idsocio " +
            "WHERE sa.estado IN ('Ausencia Injustificada', 'Ausencia Justificada') " +
            "GROUP BY s.idsocio, s.nombresocio, s.apellidopaternosocio, s.apellidomaternosocio " +
            "HAVING COUNT(sa.idsocioasistencia) >= :threshold " +
            "ORDER BY totalAusencias DESC", nativeQuery = true)
    List<Object[]> findSociosWithHighAbsences(@Param("threshold") int threshold);

    // Best attendance member by category (5 categories)
    @Query(value = "WITH attendance_stats AS ( " +
            "    SELECT s.idsocio, " +
            "           CONCAT(s.nombresocio, ' ', s.apellidopaternosocio, ' ', COALESCE(s.apellidomaternosocio, '')) as nombreCompleto, "
            +
            "           s.tipo as categoria, " +
            "           COUNT(CASE WHEN sa.estado = 'Presente' THEN 1 END) as presentes, " +
            "           COUNT(sa.idsocioasistencia) as total " +
            "    FROM socios s " +
            "    LEFT JOIN socioasistencia sa ON s.idsocio = sa.idsocio " +
            "    WHERE s.tipo IN ('Abarrotes', 'Verduras', 'Frutas', 'Comidas', 'Productos Varios') " +
            "    GROUP BY s.idsocio, s.nombresocio, s.apellidopaternosocio, s.apellidomaternosocio, s.tipo " +
            "), " +
            "ranked AS ( " +
            "    SELECT nombreCompleto, categoria, " +
            "           CASE WHEN total > 0 THEN (presentes::DECIMAL / total * 100) ELSE 0 END as porcentaje, " +
            "           ROW_NUMBER() OVER (PARTITION BY categoria ORDER BY " +
            "           CASE WHEN total > 0 THEN (presentes::DECIMAL / total) ELSE 0 END DESC) as rank " +
            "    FROM attendance_stats " +
            ") " +
            "SELECT nombreCompleto, categoria, porcentaje " +
            "FROM ranked " +
            "WHERE rank = 1 " +
            "ORDER BY categoria", nativeQuery = true)
    List<Object[]> findBestAttendeeByCategory();
}
