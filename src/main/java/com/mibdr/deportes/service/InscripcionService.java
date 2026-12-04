package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Inscripcion;
import com.mibdr.deportes.repository.InscripcionRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
public class InscripcionService {

    private final InscripcionRepository repo;
    private final EventoService eventos;

    public InscripcionService(InscripcionRepository repo, EventoService eventos) {
        this.repo = repo;
        this.eventos = eventos;
    }

    public List<Inscripcion> deEvento(Integer idEvento, boolean ordenarPorPosicion) {
        eventos.verificarQueExiste(idEvento);
        return repo.findByEvento(idEvento, ordenarPorPosicion);
    }

    public List<Inscripcion> deUsuario(Integer idUsuario) {
        return repo.findByUsuario(idUsuario);
    }

    public Inscripcion inscribir(Integer idUsuario, Integer idEvento, Integer dorsal) {
        eventos.verificarQueExiste(idEvento);
        repo.insert(idUsuario, idEvento, dorsal);
        return repo.find(idUsuario, idEvento).orElseThrow();
    }

    // vacio si no estaba inscrito
    public Optional<Inscripcion> cargarResultado(Integer idUsuario, Integer idEvento, String tiempo, Integer posicion) {
        if (!repo.updateResultado(idUsuario, idEvento, tiempo, posicion)) {
            return Optional.empty();
        }
        return repo.find(idUsuario, idEvento);
    }

    public boolean desinscribir(Integer idUsuario, Integer idEvento) {
        return repo.delete(idUsuario, idEvento);
    }
}
