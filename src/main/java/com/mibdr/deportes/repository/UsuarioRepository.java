package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Credenciales;
import com.mibdr.deportes.data.Usuario;
import java.util.Optional;

public interface UsuarioRepository {
    Optional<Usuario> findById(Integer id);
    boolean existsById(Integer id);
    Optional<Credenciales> findCredenciales(String correo);
    Usuario insert(Usuario usuario, String contrasenaHash);
    Optional<Usuario> update(Integer id, Usuario usuario);
    void updateContrasena(Integer id, String contrasenaHash);
    boolean deleteById(Integer id);
}
