package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Dispositivo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


@Repository
public class JdbcDispositivoRepository implements DispositivoRepository {

    private static final String COLUMNAS = "ID_dispositivo, ID_usuario, tipo, marca, modelo, anio";
    private static final String SELECT = "select " + COLUMNAS + " from dispositivo";

    private final JdbcTemplate jdbcTemplate;

    public JdbcDispositivoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Dispositivo> findByUsuario(Integer idUsuario) {
        return jdbcTemplate.query(SELECT + " where ID_usuario = ? order by ID_dispositivo",
                JdbcDispositivoRepository::map, idUsuario);
    }

    @Override
    public Optional<Dispositivo> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where ID_dispositivo = ?", JdbcDispositivoRepository::map, id)
                .stream().findFirst();
    }

    // si el tipo no es uno de los permitidos o el anio no tiene sentido, la BD lo frena (check) -> 400
    @Override
    public Dispositivo insert(Integer idUsuario, Dispositivo d) {
        return jdbcTemplate.queryForObject(
                "insert into dispositivo (ID_usuario, tipo, marca, modelo, anio) values (?, ?, ?, ?, ?) returning " + COLUMNAS,
                JdbcDispositivoRepository::map,
                idUsuario, d.getTipo(), d.getMarca(), d.getModelo(), d.getAnio());
    }

    // el dueno no se cambia, solo los datos del aparato
    @Override
    public Optional<Dispositivo> update(Integer id, Dispositivo d) {
        return jdbcTemplate.query(
                        "update dispositivo set tipo = ?, marca = ?, modelo = ?, anio = ? where ID_dispositivo = ? returning " + COLUMNAS,
                        JdbcDispositivoRepository::map,
                        d.getTipo(), d.getMarca(), d.getModelo(), d.getAnio(), id)
                .stream().findFirst();
    }

    // la BD lo quita de las sesiones donde se uso (cascade en sesionXdispositivo); las sesiones quedan
    @Override
    public boolean deleteById(Integer id) {
        return jdbcTemplate.update("delete from dispositivo where ID_dispositivo = ?", id) > 0;
    }

    private static Dispositivo map(ResultSet rs, int rowNum) throws SQLException {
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
