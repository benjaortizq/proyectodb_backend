package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Dispositivo;
import com.mibdr.deportes.data.Sesion;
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
public class JdbcSesionRepository implements SesionRepository {

    // se lee de la vista vw_metricas_entreno porque ahi ya vienen calculados la duracion, el ritmo
    // y la velocidad. se une con sesion solo para sacar ID_ruta y es_interior (la vista no los trae).
    // duracion y ritmo son INTERVAL: con ::text salen como "00:49:10"
    private static final String SELECT = """
            select v.ID_sesion, v.ID_usuario, v.ID_tipo, v.tipo_actividad, s.ID_ruta, v.ruta,
                   v.ID_evento, v.evento, v.fecha, v.hora_inicio, v.hora_finalizacion, s.es_interior,
                   v.distancia_km, v.bpm_promedio, v.calorias,
                   v.duracion::text as duracion, v.ritmo_por_km::text as ritmo_por_km, v.velocidad_kmh
            from vw_metricas_entreno v
                join sesion s on s.ID_sesion = v.ID_sesion
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcSesionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // filtros opcionales, igual que en eventos: solo se agregan los que vienen. las mas recientes primero
    @Override
    public List<Sesion> findByUsuario(Integer idUsuario, LocalDate desde, LocalDate hasta, Integer idTipo, Integer idEvento) {
        StringBuilder sql = new StringBuilder(SELECT).append(" where v.ID_usuario = ?");
        List<Object> params = new ArrayList<>();
        params.add(idUsuario);
        if (desde != null) {
            sql.append(" and v.fecha >= ?");
            params.add(desde);
        }
        if (hasta != null) {
            sql.append(" and v.fecha <= ?");
            params.add(hasta);
        }
        if (idTipo != null) {
            sql.append(" and v.ID_tipo = ?");
            params.add(idTipo);
        }
        if (idEvento != null) {
            sql.append(" and v.ID_evento = ?");
            params.add(idEvento);
        }
        sql.append(" order by v.fecha desc, v.hora_inicio desc");
        return jdbcTemplate.query(sql.toString(), JdbcSesionRepository::map, params.toArray());
    }

    @Override
    public Optional<Sesion> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where v.ID_sesion = ?", JdbcSesionRepository::map, id)
                .stream().findFirst();
    }

    // la BD revisa: horas (inicio antes que fin), interior sin ruta / exterior con ruta,
    // distancia positiva, bpm en rango, calorias no negativas -> si algo falla, 400
    @Override
    public Integer insert(Integer idUsuario, Sesion s) {
        return jdbcTemplate.queryForObject("""
                insert into sesion (ID_usuario, ID_tipo, ID_ruta, ID_evento, fecha, hora_inicio, hora_finalizacion,
                                    es_interior, distancia_km, bpm_promedio, calorias)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                returning ID_sesion
                """, Integer.class,
                idUsuario, s.getIdTipo(), s.getIdRuta(), s.getIdEvento(), s.getFecha(), s.getHoraInicio(),
                s.getHoraFinalizacion(), s.getEsInterior(), s.getDistanciaKm(), s.getBpmPromedio(), s.getCalorias());
    }

    // el dueno no se cambia
    @Override
    public boolean update(Integer id, Sesion s) {
        return jdbcTemplate.update("""
                update sesion
                set ID_tipo = ?, ID_ruta = ?, ID_evento = ?, fecha = ?, hora_inicio = ?, hora_finalizacion = ?,
                    es_interior = ?, distancia_km = ?, bpm_promedio = ?, calorias = ?
                where ID_sesion = ?
                """,
                s.getIdTipo(), s.getIdRuta(), s.getIdEvento(), s.getFecha(), s.getHoraInicio(), s.getHoraFinalizacion(),
                s.getEsInterior(), s.getDistanciaKm(), s.getBpmPromedio(), s.getCalorias(), id) > 0;
    }

    // la BD borra en cascada los registros de dispositivos usados en la sesion
    @Override
    public boolean deleteById(Integer id) {
        return jdbcTemplate.update("delete from sesion where ID_sesion = ?", id) > 0;
    }

    @Override
    public List<Dispositivo> findDispositivos(Integer idSesion) {
        return jdbcTemplate.query("""
                select d.ID_dispositivo, d.ID_usuario, d.tipo, d.marca, d.modelo, d.anio
                from sesionXdispositivo sd
                    join dispositivo d on d.ID_dispositivo = sd.ID_dispositivo
                where sd.ID_sesion = ?
                order by d.ID_dispositivo
                """, JdbcSesionRepository::mapDispositivo, idSesion);
    }

    // si ya estaba agregado (PK sesion + dispositivo) la BD lo frena -> 409
    @Override
    public void agregarDispositivo(Integer idSesion, Integer idDispositivo) {
        jdbcTemplate.update("insert into sesionXdispositivo (ID_sesion, ID_dispositivo) values (?, ?)",
                idSesion, idDispositivo);
    }

    @Override
    public boolean quitarDispositivo(Integer idSesion, Integer idDispositivo) {
        return jdbcTemplate.update("delete from sesionXdispositivo where ID_sesion = ? and ID_dispositivo = ?",
                idSesion, idDispositivo) > 0;
    }

    private static Sesion map(ResultSet rs, int rowNum) throws SQLException {
        Sesion s = new Sesion();
        s.setIdSesion(rs.getInt("ID_sesion"));
        s.setIdUsuario(rs.getInt("ID_usuario"));
        s.setIdTipo(rs.getInt("ID_tipo"));
        s.setTipoActividad(rs.getString("tipo_actividad"));
        s.setIdRuta(rs.getObject("ID_ruta", Integer.class));       // getObject para que el null quede null y no 0
        s.setRuta(rs.getString("ruta"));
        s.setIdEvento(rs.getObject("ID_evento", Integer.class));
        s.setEvento(rs.getString("evento"));
        s.setFecha(rs.getObject("fecha", LocalDate.class));
        s.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        s.setHoraFinalizacion(rs.getObject("hora_finalizacion", LocalTime.class));
        s.setEsInterior(rs.getBoolean("es_interior"));
        s.setDistanciaKm(rs.getBigDecimal("distancia_km"));
        s.setBpmPromedio(rs.getObject("bpm_promedio", Integer.class));
        s.setCalorias(rs.getObject("calorias", Integer.class));
        s.setDuracion(rs.getString("duracion"));
        s.setRitmoPorKm(rs.getString("ritmo_por_km"));
        s.setVelocidadKmh(rs.getBigDecimal("velocidad_kmh"));
        return s;
    }

    private static Dispositivo mapDispositivo(ResultSet rs, int rowNum) throws SQLException {
        Dispositivo d = new Dispositivo();
        d.setIdDispositivo(rs.getInt("ID_dispositivo"));
        d.setIdUsuario(rs.getInt("ID_usuario"));
        d.setTipo(rs.getString("tipo"));
        d.setMarca(rs.getString("marca"));
        d.setModelo(rs.getString("modelo"));
        d.setAnio(rs.getInt("anio"));
        return d;
    }
}
