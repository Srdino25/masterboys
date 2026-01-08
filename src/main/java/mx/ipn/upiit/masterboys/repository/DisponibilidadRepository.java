package mx.ipn.upiit.masterboys.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DisponibilidadRepository {

    private final JdbcTemplate jdbc;

    public DisponibilidadRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Recursos requeridos por ESTA cotización (evento) */
    public List<Object[]> requeridosPorRecurso(Long eventoId) {
        String sql = """
            SELECT oc.recurso_id, SUM(oc.unidades_consumidas * ei.cantidad) AS req
            FROM evento_items ei
            JOIN oferta_componentes oc ON oc.oferta_id = ei.oferta_id
            WHERE ei.evento_id = ?
            GROUP BY oc.recurso_id
        """;

        return jdbc.query(sql,
                (rs, rowNum) -> new Object[]{ rs.getLong("recurso_id"), rs.getInt("req") },
                eventoId
        );
    }

    /** Recursos ya usados por otros eventos en el MISMO horario (traslape) */
    public List<Object[]> usadosEnTraslape(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long eventoId) {
        String sql = """
            SELECT oc.recurso_id, SUM(oc.unidades_consumidas * ei.cantidad) AS usados
            FROM eventos e
            JOIN evento_items ei ON ei.evento_id = e.id
            JOIN oferta_componentes oc ON oc.oferta_id = ei.oferta_id
            WHERE e.fecha = ?
              AND ( ? IS NULL OR e.id <> ? )
              AND e.estatus IN ('COTIZADO','PENDIENTE','CONFIRMADO')
              AND NOT (e.hora_fin <= ? OR e.hora_inicio >= ?)
            GROUP BY oc.recurso_id
        """;

        return jdbc.query(sql,
                (rs, rowNum) -> new Object[]{ rs.getLong("recurso_id"), rs.getInt("usados") },
                fecha,
                eventoId, eventoId,
                java.sql.Time.valueOf(horaInicio),
                java.sql.Time.valueOf(horaFin)
        );
    }

    /** Regla: máximo 2 eventos por día */
    public long countEventosActivosEnDia(LocalDate fecha, Long eventoId) {
        String sql = """
            SELECT COUNT(*)
            FROM eventos e
            WHERE e.fecha = ?
              AND ( ? IS NULL OR e.id <> ? )
              AND e.estatus IN ('COTIZADO','PENDIENTE','CONFIRMADO')
        """;

        Long count = jdbc.queryForObject(sql, Long.class, fecha, eventoId, eventoId);
        return (count == null) ? 0 : count;
    }
}
