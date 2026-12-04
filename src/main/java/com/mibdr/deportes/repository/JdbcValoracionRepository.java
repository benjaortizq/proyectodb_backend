package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Valoracion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Repository
public class JdbcValoracionRepository implements ValoracionRepository {

    private static final String SELECT = """
            select v.ID_usuario, u.nombre_completo, v.ID_ruta, r.nombre_ruta,
                   v.calificacion, v.comentario, v.fecha
            from valoracion_ruta v
                join usuario u on u.ID_usuario = v.ID_usuario
                join ruta r    on r.ID_ruta    = v.ID_ruta
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcValoracionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Valoracion> findByRuta(Integer idRuta) {
        return jdbcTemplate.query(SELECT + " where v.ID_ruta = ? order by v.fecha desc",
                JdbcValoracionRepository::map, idRuta);
    }

    @Override
    public List<Valoracion> findByUsuario(Integer idUsuario) {
        return jdbcTemplate.query(SELECT + " where v.ID_usuario = ? order by v.fecha desc",
                JdbcValoracionRepository::map, idUsuario);
    }

    @Override
    public Optional<Valoracion> find(Integer idUsuario, Integer idRuta) {
        return jdbcTemplate.query(SELECT + " where v.ID_usuario = ? and v.ID_ruta = ?",
                JdbcValoracionRepository::map, idUsuario, idRuta)
                .stream().findFirst();
    }

    // la PK es usuario + ruta: si ya la habia calificado se actualiza en vez de dar error
    // (insert ... on conflict do update, tambien conocido como "upsert")
    @Override
    public void guardar(Integer idUsuario, Integer idRuta, Integer calificacion, String comentario) {
        jdbcTemplate.update("""
                insert into valoracion_ruta (ID_usuario, ID_ruta, calificacion, comentario)
                values (?, ?, ?, ?)
                on conflict (ID_usuario, ID_ruta) do update
                    set calificacion = excluded.calificacion,
                        comentario   = excluded.comentario,
                        fecha        = current_date
                """, idUsuario, idRuta, calificacion, comentario);
    }

    @Override
    public boolean delete(Integer idUsuario, Integer idRuta) {
        return jdbcTemplate.update("delete from valoracion_ruta where ID_usuario = ? and ID_ruta = ?",
                idUsuario, idRuta) > 0;
    }

    private static Valoracion map(ResultSet rs, int rowNum) throws SQLException {
        Valoracion v = new Valoracion();
        v.setIdUsuario(rs.getInt("ID_usuario"));
        v.setNombreUsuario(rs.getString("nombre_completo"));
        v.setIdRuta(rs.getInt("ID_ruta"));
        v.setNombreRuta(rs.getString("nombre_ruta"));
        v.setCalificacion(rs.getInt("calificacion"));
        v.setComentario(rs.getString("comentario"));
        v.setFecha(rs.getObject("fecha", LocalDate.class));
        return v;
    }
}
