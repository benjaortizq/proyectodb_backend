package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Usuario;
import com.mibdr.deportes.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    // registrarse: la contrasena es obligatoria y se guarda como hash
    public Usuario crear(Usuario usuario) {
        return repo.insert(usuario, auth.hashear(usuario.getContrasena()));
    }

    // si el body trae contrasena, tambien se cambia. @Transactional: o se guardan
    // los dos cambios o ninguno
    @Transactional
    public Optional<Usuario> actualizar(Integer id, Usuario usuario) {
        Optional<Usuario> actualizado = repo.update(id, usuario);
        if (actualizado.isPresent() && usuario.getContrasena() != null) {
            repo.updateContrasena(id, auth.hashear(usuario.getContrasena()));
        }
        return actualizado;
    }

    public boolean eliminar(Integer id) {
        boolean borrado = repo.deleteById(id);
        if (borrado) {
            auth.cerrarSesionesDe(id);
        }
        return borrado;
    }
}
