package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Valoracion;
import com.mibdr.deportes.repository.ValoracionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;


@Service
public class ValoracionService {

    private final ValoracionRepository repo;
    private final RutaService rutas;
    private final UsuarioService usuarios;

    public ValoracionService(ValoracionRepository repo, RutaService rutas, UsuarioService usuarios) {
        this.repo = repo;
        this.rutas = rutas;
        this.usuarios = usuarios;
    }

    public List<Valoracion> deRuta(Integer idRuta) {
        rutas.verificarQueExiste(idRuta);
        return repo.findByRuta(idRuta);
    }

    public List<Valoracion> deUsuario(Integer idUsuario) {
        if (!usuarios.existe(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario " + idUsuario);
        }
        return repo.findByUsuario(idUsuario);
    }

    // crea o actualiza. si la calificacion no esta entre 1 y 5 la BD la frena (400)
    public Valoracion guardar(Integer idUsuario, Integer idRuta, Valoracion valoracion) {
        rutas.verificarQueExiste(idRuta);
        repo.guardar(idUsuario, idRuta, valoracion.getCalificacion(), valoracion.getComentario());
        return repo.find(idUsuario, idRuta).orElseThrow();
    }

    public boolean eliminar(Integer idUsuario, Integer idRuta) {
        return repo.delete(idUsuario, idRuta);
    }
}
