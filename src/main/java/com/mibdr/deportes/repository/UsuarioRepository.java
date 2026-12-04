package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Usuario;
import java.util.Optional;

public interface UsuarioRepository {
    Optional<Usuario> findById(Integer id);
    boolean existsById(Integer id);
    Optional<Integer> findIdPorCorreo(String correo);
    Usuario insert(Usuario usuario);
    Optional<Usuario> update(Integer id, Usuario usuario);
    boolean deleteById(Integer id);
}
