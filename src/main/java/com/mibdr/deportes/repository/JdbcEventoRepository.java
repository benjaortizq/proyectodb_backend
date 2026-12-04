package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Evento;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Repository
public class JdbcEventoRepository implements EventoRepository {

    private static final String SELECT = """
            select e.ID_evento, e.ID_tipo, t.nombre_tipo_actividad, e.nombre_evento, e.fecha,
                   e.hora_inicio, e.hora_cierre, e.ubicacion,
                   (select count(*) from inscripcion i where i.ID_evento = e.ID_evento) as cantidad_inscritos
            from evento e
                join tipo_actividad t on t.ID_tipo = e.ID_tipo
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcEventoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // filtros opcionales, igual que en rutas: solo se agregan los que vienen
    @Override
    public List<Evento> findAll(Integer idTipo, LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(SELECT).append(" where true");
        List<Object> params = new ArrayList<>();
        if (idTipo != null) {
            sql.append(" and e.ID_tipo = ?");
            params.add(idTipo);
        }
        if (desde != null) {
            sql.append(" and e.fecha >= ?");
            params.add(desde);
        }
        if (hasta != null) {
            sql.append(" and e.fecha <= ?");
            params.add(hasta);
        }
        sql.append(" order by e.fecha, e.hora_inicio");
        return jdbcTemplate.query(sql.toString(), JdbcEventoRepository::map, params.toArray());
    }

    @Override
    public Optional<Evento> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where e.ID_evento = ?", JdbcEventoRepository::map, id)
                .stream().findFirst();
    }

    @Override
    public boolean existsById(Integer id) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "select exists (select 1 from evento where ID_evento = ?)", Boolean.class, id));
    }

    private static Evento map(ResultSet rs, int rowNum) throws SQLException {
        Evento e = new Evento();
        e.setIdEvento(rs.getInt("ID_evento"));
        e.setIdTipo(rs.getInt("ID_tipo"));
        e.setTipoActividad(rs.getString("nombre_tipo_actividad"));
        e.setNombre(rs.getString("nombre_evento"));
        e.setFecha(rs.getObject("fecha", LocalDate.class));
        e.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        e.setHoraCierre(rs.getObject("hora_cierre", LocalTime.class));
        e.setUbicacion(rs.getString("ubicacion"));
        e.setCantidadInscritos(rs.getInt("cantidad_inscritos"));
        return e;
    }
}
