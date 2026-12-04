package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Dispositivo;
import com.mibdr.deportes.repository.DispositivoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;


@Service
public class DispositivoService {

    private final DispositivoRepository repo;

    public DispositivoService(DispositivoRepository repo) {
        this.repo = repo;
    }

    public List<Dispositivo> deUsuario(Integer idUsuario) {
        return repo.findByUsuario(idUsuario);
    }

    public Optional<Dispositivo> buscar(Integer id) {
        return repo.findById(id);
    }

    // el dueno es el usuario del token, no lo que venga en el body
    public Dispositivo crear(Integer idUsuario, Dispositivo dispositivo) {
        return repo.insert(idUsuario, dispositivo);
    }

    public Optional<Dispositivo> actualizar(Integer id, Dispositivo dispositivo) {
        return repo.update(id, dispositivo);
    }

    public boolean eliminar(Integer id) {
        return repo.deleteById(id);
    }

    // lo usan las sesiones: el dispositivo tiene que existir (404) y ser del mismo usuario (403)
    // esto lo revisa la API porque la BD no puede revisarlo con un constraint
    public void verificarQueEsDe(Integer idDispositivo, Integer idUsuario) {
        Dispositivo d = repo.findById(idDispositivo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el dispositivo " + idDispositivo));
        if (!d.getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El dispositivo " + idDispositivo + " no es suyo");
        }
    }
}
