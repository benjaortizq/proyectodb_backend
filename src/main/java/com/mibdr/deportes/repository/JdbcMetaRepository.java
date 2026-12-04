package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Meta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Repository
public class JdbcMetaRepository implements MetaRepository {

    // left join con evento porque la meta puede no tener evento
    private static final String SELECT = """
            select m.ID_meta, m.ID_usuario, m.ID_evento, e.nombre_evento, m.descripcion, m.valor_objetivo,
                   m.unidad, m.fecha_inicio, m.fecha_finalizacion, m.estado
            from meta m
                left join evento e on e.ID_evento = m.ID_evento
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcMetaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // filtros opcionales: ?estado=cumplida  ?evento=5
    @Override
    public List<Meta> findByUsuario(Integer idUsuario, String estado, Integer idEvento) {
        StringBuilder sql = new StringBuilder(SELECT).append(" where m.ID_usuario = ?");
        List<Object> params = new ArrayList<>();
        params.add(idUsuario);
        if (estado != null && !estado.isBlank()) {
            sql.append(" and m.estado = ?");
            params.add(estado);
        }
        if (idEvento != null) {
            sql.append(" and m.ID_evento = ?");
            params.add(idEvento);
        }
        sql.append(" order by m.fecha_inicio desc");
        return jdbcTemplate.query(sql.toString(), JdbcMetaRepository::map, params.toArray());
    }

    @Override
    public Optional<Meta> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where m.ID_meta = ?", JdbcMetaRepository::map, id)
                .stream().findFirst();
    }

    // la BD revisa: unidad y estado validos, valor positivo, fecha final no antes que la inicial -> 400
    @Override
    public Meta insert(Integer idUsuario, Meta m) {
        Integer id = jdbcTemplate.queryForObject("""
                insert into meta (ID_usuario, ID_evento, descripcion, valor_objetivo, unidad,
                                  fecha_inicio, fecha_finalizacion, estado)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                returning ID_meta
                """, Integer.class,
                idUsuario, m.getIdEvento(), m.getDescripcion(), m.getValorObjetivo(), m.getUnidad(),
                m.getFechaInicio(), m.getFechaFinalizacion(), m.getEstado());
        return findById(id).orElseThrow();
    }

    @Override
    public Optional<Meta> update(Integer id, Meta m) {
        int filas = jdbcTemplate.update("""
                update meta
                set ID_evento = ?, descripcion = ?, valor_objetivo = ?, unidad = ?,
                    fecha_inicio = ?, fecha_finalizacion = ?, estado = ?
                where ID_meta = ?
                """,
                m.getIdEvento(), m.getDescripcion(), m.getValorObjetivo(), m.getUnidad(),
                m.getFechaInicio(), m.getFechaFinalizacion(), m.getEstado(), id);
        return filas > 0 ? findById(id) : Optional.empty();
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbcTemplate.update("delete from meta where ID_meta = ?", id) > 0;
    }

    // sale de la vista: cuantas sesiones, cuantos km y cuantos segundos entreno en ese periodo
    // extract(epoch ...) pasa la duracion (INTERVAL) a segundos para poder convertirla a minutos u horas
    @Override
    public Totales totalesEntre(Integer idUsuario, LocalDate desde, LocalDate hasta) {
        return jdbcTemplate.queryForObject("""
                select count(*)                                      as sesiones,
                       coalesce(sum(distancia_km), 0)                as km,
                       coalesce(extract(epoch from sum(duracion)), 0) as segundos
                from vw_metricas_entreno
                where ID_usuario = ? and fecha between ? and ?
                """,
                (rs, n) -> new Totales(rs.getInt("sesiones"), rs.getBigDecimal("km"), rs.getBigDecimal("segundos")),
                idUsuario, desde, hasta);
    }

    private static Meta map(ResultSet rs, int rowNum) throws SQLException {
        Meta m = new Meta();
        m.setIdMeta(rs.getInt("ID_meta"));
        m.setIdUsuario(rs.getInt("ID_usuario"));
        m.setIdEvento(rs.getObject("ID_evento", Integer.class));   // getObject para que el null quede null
        m.setEvento(rs.getString("nombre_evento"));
        m.setDescripcion(rs.getString("descripcion"));
        m.setValorObjetivo(rs.getBigDecimal("valor_objetivo"));
        m.setUnidad(rs.getString("unidad"));
        m.setFechaInicio(rs.getObject("fecha_inicio", LocalDate.class));
        m.setFechaFinalizacion(rs.getObject("fecha_finalizacion", LocalDate.class));
        m.setEstado(rs.getString("estado"));
        return m;
    }
}
