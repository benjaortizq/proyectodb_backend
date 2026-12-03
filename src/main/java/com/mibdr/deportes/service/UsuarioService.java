package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Usuario;
import com.mibdr.deportes.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
public class UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public List<Usuario> listar() {
        return repo.findAll();
    }

    public Optional<Usuario> buscar(Integer id) {
        return repo.findById(id);
    }

    public Usuario crear(Usuario usuario) {
        return repo.insert(usuario);
    }

    public Optional<Usuario> actualizar(Integer id, Usuario usuario) {
        return repo.update(id, usuario);
    }

    public boolean eliminar(Integer id) {
        return repo.deleteById(id);
    }
}
