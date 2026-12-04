package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Ruta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Repository
public class JdbcRutaRepository implements RutaRepository {

    // cada ruta con el promedio y la cantidad de valoraciones.
    // left join para que salgan tambien las rutas que nadie ha calificado
    private static final String SELECT = """
            select r.ID_ruta, r.nombre_ruta, r.ubicacion, r.desnivel, r.tipo_superficie, r.distancia_km,
                   round(avg(v.calificacion), 1) as calificacion_promedio,
                   count(v.ID_usuario)           as cantidad_valoraciones
            from ruta r
                left join valoracion_ruta v on v.ID_ruta = r.ID_ruta
            """;
    private static final String GROUP_BY = " group by r.ID_ruta";

    private final JdbcTemplate jdbcTemplate;

    public JdbcRutaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // los filtros son opcionales: solo se agrega el "and" de los que vienen.
    // el "where true" es para poder pegar todos los filtros con "and" sin revisar cual es el primero
    @Override
    public List<Ruta> findAll(String superficie, String ubicacion) {
        StringBuilder sql = new StringBuilder(SELECT).append(" where true");
        List<Object> params = new ArrayList<>();
        if (superficie != null && !superficie.isBlank()) {
            sql.append(" and r.tipo_superficie = ?");
            params.add(superficie);
        }
        if (ubicacion != null && !ubicacion.isBlank()) {
            sql.append(" and r.ubicacion ilike ?");   // ilike = like sin importar mayusculas
            params.add("%" + ubicacion + "%");
        }
        sql.append(GROUP_BY).append(" order by r.ID_ruta");
        return jdbcTemplate.query(sql.toString(), JdbcRutaRepository::map, params.toArray());
    }

    @Override
    public Optional<Ruta> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where r.ID_ruta = ?" + GROUP_BY, JdbcRutaRepository::map, id)
                .stream().findFirst();
    }

    @Override
    public boolean existsById(Integer id) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "select exists (select 1 from ruta where ID_ruta = ?)", Boolean.class, id));
    }

    // devuelve el id que genero la BD
    @Override
    public Integer insert(Ruta r) {
        return jdbcTemplate.queryForObject(
                "insert into ruta (nombre_ruta, ubicacion, desnivel, tipo_superficie, distancia_km) values (?, ?, ?, ?, ?) returning ID_ruta",
                Integer.class,
                r.getNombre(), r.getUbicacion(), r.getDesnivel(), r.getTipoSuperficie(), r.getDistanciaKm());
    }

    private static Ruta map(ResultSet rs, int rowNum) throws SQLException {
        Ruta ruta = new Ruta();
        ruta.setIdRuta(rs.getInt("ID_ruta"));
        ruta.setNombre(rs.getString("nombre_ruta"));
        ruta.setUbicacion(rs.getString("ubicacion"));
        ruta.setDesnivel(rs.getInt("desnivel"));
        ruta.setTipoSuperficie(rs.getString("tipo_superficie"));
        ruta.setDistanciaKm(rs.getBigDecimal("distancia_km"));
        ruta.setCalificacionPromedio(rs.getBigDecimal("calificacion_promedio"));
        ruta.setCantidadValoraciones(rs.getInt("cantidad_valoraciones"));
        return ruta;
    }
}
