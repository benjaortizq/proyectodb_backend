package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.TipoActividad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.sql.ResultSet;
import java.sql.SQLException;


// aqui solo tenemos select id, nombre y descripcion
@Repository
public class JdbcTipoActividadRepository implements TipoActividadRepository {
    private static final String SELECT =
            "select ID_tipo, nombre_tipo_actividad, descripcion from tipo_actividad";

    private final JdbcTemplate jdbcTemplate;
    public JdbcTipoActividadRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    // con map, convertimos cada fila en un objeto tipo "tipoactividad"
    @Override
    public List<TipoActividad> findAll() {
        return jdbcTemplate.query(SELECT + " order by ID_tipo", JdbcTipoActividadRepository::map);
    }

    //
    @Override
    public Optional<TipoActividad> findById(Integer Id) {
        return jdbcTemplate.query(SELECT + " where ID_Tipo = ?", JdbcTipoActividadRepository::map).stream().findFirst();
    }

    private static TipoActividad map(ResultSet rs, int rowNum) throws SQLException {
        TipoActividad tipoActividad = new TipoActividad();
        tipoActividad.setIdTipo(rs.getInt("ID_Tipo"));
        tipoActividad.setNombre(rs.getString("nombre_tipo_actividad"));
        tipoActividad.setDescripcion(rs.getString("descripcion"));
        return tipoActividad;
    }


}
