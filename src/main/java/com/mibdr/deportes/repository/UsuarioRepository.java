package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
    List<Usuario> findAll();
    Optional<Usuario> findById(Integer id);
    Usuario insert(Usuario usuario);
    Optional<Usuario> update(Integer id, Usuario usuario);
    boolean deleteById(Integer id);
}
