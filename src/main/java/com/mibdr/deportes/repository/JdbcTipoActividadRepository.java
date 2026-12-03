package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.TipoActividad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.sql.ResultSet;
import java.sql.SQLException;


@Repository
public class JdbcTipoActividadRepository implements TipoActividadRepository {
    private static final String COLUMNAS = "ID_tipo, nombre_tipo_actividad, descripcion";
    private static final String SELECT = "select " + COLUMNAS + " from tipo_actividad";

    private final JdbcTemplate jdbcTemplate;
    public JdbcTipoActividadRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    // con map, convertimos cada fila en un objeto tipo "tipoactividad"
    @Override
    public List<TipoActividad> findAll() {
        return jdbcTemplate.query(SELECT + " order by ID_tipo", JdbcTipoActividadRepository::map);
    }

    @Override
    public Optional<TipoActividad> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where ID_tipo = ?", JdbcTipoActividadRepository::map, id)
                .stream().findFirst();
    }

    // ID_tipo no es SERIAL, entonces el id viene en el body
    // "returning" hace que postgres devuelva la fila tal como quedo guardada
    @Override
    public TipoActividad insert(TipoActividad t) {
        return jdbcTemplate.queryForObject(
                "insert into tipo_actividad (" + COLUMNAS + ") values (?, ?, ?) returning " + COLUMNAS,
                JdbcTipoActividadRepository::map,
                t.getIdTipo(), t.getNombre(), t.getDescripcion());
    }

    // el id no se cambia: eventos y sesiones apuntan a el
    // si no existe ese id no devuelve ninguna fila -> Optional vacio
    @Override
    public Optional<TipoActividad> update(Integer id, TipoActividad t) {
        return jdbcTemplate.query(
                "update tipo_actividad set nombre_tipo_actividad = ?, descripcion = ? where ID_tipo = ? returning " + COLUMNAS,
                JdbcTipoActividadRepository::map,
                t.getNombre(), t.getDescripcion(), id)
                .stream().findFirst();
    }

    // devuelve true si borro algo. si hay eventos o sesiones de ese tipo
    // la BD frena el borrado (restrict) y el ManejadorErrores lo convierte en 409
    @Override
    public boolean deleteById(Integer id) {
        return jdbcTemplate.update("delete from tipo_actividad where ID_tipo = ?", id) > 0;
    }

    private static TipoActividad map(ResultSet rs, int rowNum) throws SQLException {
        TipoActividad tipoActividad = new TipoActividad();
        tipoActividad.setIdTipo(rs.getInt("ID_tipo"));
        tipoActividad.setNombre(rs.getString("nombre_tipo_actividad"));
        tipoActividad.setDescripcion(rs.getString("descripcion"));
        return tipoActividad;
    }


}
