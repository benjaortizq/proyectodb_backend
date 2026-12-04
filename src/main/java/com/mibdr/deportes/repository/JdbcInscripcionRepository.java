package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Inscripcion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Repository
public class JdbcInscripcionRepository implements InscripcionRepository {

    // tiempo es INTERVAL: con ::text sale como "01:52:30"
    private static final String SELECT = """
            select i.ID_usuario, u.nombre_completo, i.ID_evento, e.nombre_evento, e.fecha,
                   i.dorsal, i.tiempo::text as tiempo, i.posicion
            from inscripcion i
                join usuario u on u.ID_usuario = i.ID_usuario
                join evento e  on e.ID_evento  = i.ID_evento
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcInscripcionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // por defecto ordenado por dorsal. con ordenarPorPosicion sale como tabla de resultados
    // (los que no tienen posicion todavia van al final)
    @Override
    public List<Inscripcion> findByEvento(Integer idEvento, boolean ordenarPorPosicion) {
        String orden = ordenarPorPosicion ? " order by i.posicion nulls last, i.dorsal" : " order by i.dorsal";
        return jdbcTemplate.query(SELECT + " where i.ID_evento = ?" + orden,
                JdbcInscripcionRepository::map, idEvento);
    }

    @Override
    public List<Inscripcion> findByUsuario(Integer idUsuario) {
        return jdbcTemplate.query(SELECT + " where i.ID_usuario = ? order by e.fecha",
                JdbcInscripcionRepository::map, idUsuario);
    }

    @Override
    public Optional<Inscripcion> find(Integer idUsuario, Integer idEvento) {
        return jdbcTemplate.query(SELECT + " where i.ID_usuario = ? and i.ID_evento = ?",
                JdbcInscripcionRepository::map, idUsuario, idEvento)
                .stream().findFirst();
    }

    // si ya esta inscrito (PK) o el dorsal ya lo tiene otro (unique) la BD lo frena -> 409
    @Override
    public void insert(Integer idUsuario, Integer idEvento, Integer dorsal) {
        jdbcTemplate.update("insert into inscripcion (ID_usuario, ID_evento, dorsal) values (?, ?, ?)",
                idUsuario, idEvento, dorsal);
    }

    // coalesce: si no mandan tiempo o posicion, se queda el valor que ya tenia
    // ?::interval convierte el texto "01:52:30" a INTERVAL (si el texto no sirve, la BD lo frena -> 400)
    @Override
    public boolean updateResultado(Integer idUsuario, Integer idEvento, String tiempo, Integer posicion) {
        return jdbcTemplate.update("""
                update inscripcion
                set tiempo   = coalesce(?::interval, tiempo),
                    posicion = coalesce(?, posicion)
                where ID_usuario = ? and ID_evento = ?
                """, tiempo, posicion, idUsuario, idEvento) > 0;
    }

    @Override
    public boolean delete(Integer idUsuario, Integer idEvento) {
        return jdbcTemplate.update("delete from inscripcion where ID_usuario = ? and ID_evento = ?",
                idUsuario, idEvento) > 0;
    }

    private static Inscripcion map(ResultSet rs, int rowNum) throws SQLException {
        Inscripcion i = new Inscripcion();
        i.setIdUsuario(rs.getInt("ID_usuario"));
        i.setNombreUsuario(rs.getString("nombre_completo"));
        i.setIdEvento(rs.getInt("ID_evento"));
        i.setNombreEvento(rs.getString("nombre_evento"));
        i.setFechaEvento(rs.getObject("fecha", LocalDate.class));
        i.setDorsal(rs.getInt("dorsal"));
        i.setTiempo(rs.getString("tiempo"));
        i.setPosicion(rs.getObject("posicion", Integer.class));   // getObject para que el null quede null y no 0
        return i;
    }
}
