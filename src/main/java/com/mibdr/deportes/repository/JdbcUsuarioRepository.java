package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Credenciales;
import com.mibdr.deportes.data.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;


@Repository
public class JdbcUsuarioRepository implements UsuarioRepository {
    // ojo: contrasena_hash NO va en las columnas, asi nunca se lee sin querer
    private static final String COLUMNAS =
            "ID_usuario, nombre_completo, correo, fecha_registro, fecha_nacimiento";
    private static final String SELECT = "select " + COLUMNAS + " from usuario";

    private final JdbcTemplate jdbcTemplate;

    public JdbcUsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Usuario> findById(Integer id) {
        return jdbcTemplate.query(SELECT + " where ID_usuario = ?", JdbcUsuarioRepository::map, id)
                .stream().findFirst();
    }

    @Override
    public boolean existsById(Integer id) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "select exists (select 1 from usuario where ID_usuario = ?)", Boolean.class, id));
    }

    // para el login: se busca el correo sin importar mayusculas
    @Override
    public Optional<Credenciales> findCredenciales(String correo) {
        return jdbcTemplate.query(
                "select ID_usuario, contrasena_hash from usuario where lower(correo) = lower(?)",
                (rs, n) -> new Credenciales(rs.getInt("ID_usuario"), rs.getString("contrasena_hash")),
                correo)
                .stream().findFirst();
    }

    // ID_usuario (SERIAL) y fecha_registro (default) los pone la BD, por eso no van en el insert
    // con "returning" recuperamos el id y la fecha que se generaron
    @Override
    public Usuario insert(Usuario u, String contrasenaHash) {
        return jdbcTemplate.queryForObject(
                "insert into usuario (nombre_completo, correo, fecha_nacimiento, contrasena_hash) values (?, ?, ?, ?) returning " + COLUMNAS,
                JdbcUsuarioRepository::map,
                u.getNombreCompleto(), u.getCorreo(), u.getFechaNacimiento(), contrasenaHash);
    }

    // fecha_registro no se toca, es la fecha en que se registro
    @Override
    public Optional<Usuario> update(Integer id, Usuario u) {
        return jdbcTemplate.query(
                "update usuario set nombre_completo = ?, correo = ?, fecha_nacimiento = ? where ID_usuario = ? returning " + COLUMNAS,
                JdbcUsuarioRepository::map,
                u.getNombreCompleto(), u.getCorreo(), u.getFechaNacimiento(), id)
                .stream().findFirst();
    }

    @Override
    public void updateContrasena(Integer id, String contrasenaHash) {
        jdbcTemplate.update("update usuario set contrasena_hash = ? where ID_usuario = ?", contrasenaHash, id);
    }

    // la BD borra en cascada sus sesiones, dispositivos, inscripciones, metas y valoraciones
    @Override
    public boolean deleteById(Integer id) {
        return jdbcTemplate.update("delete from usuario where ID_usuario = ?", id) > 0;
    }

    private static Usuario map(ResultSet rs, int rowNum) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("ID_usuario"));
        usuario.setNombreCompleto(rs.getString("nombre_completo"));
        usuario.setCorreo(rs.getString("correo"));
        usuario.setFechaRegistro(rs.getObject("fecha_registro", LocalDate.class));
        usuario.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
        return usuario;
    }
}
