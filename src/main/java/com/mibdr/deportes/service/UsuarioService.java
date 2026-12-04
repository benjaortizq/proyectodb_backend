package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Usuario;
import com.mibdr.deportes.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;


@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final AuthService auth;

    public UsuarioService(UsuarioRepository repo, AuthService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public Optional<Usuario> buscar(Integer id) {
        return repo.findById(id);
    }

    public boolean existe(Integer id) {
        return repo.existsById(id);
    }

    public Usuario crear(Usuario usuario) {
        return repo.insert(usuario);
    }

    public Optional<Usuario> actualizar(Integer id, Usuario usuario) {
        return repo.update(id, usuario);
    }

    public boolean eliminar(Integer id) {
        boolean borrado = repo.deleteById(id);
        if (borrado) {
            auth.cerrarSesionesDe(id);
        }
        return borrado;
    }
}
