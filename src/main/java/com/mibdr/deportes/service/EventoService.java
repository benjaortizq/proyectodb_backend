package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Evento;
import com.mibdr.deportes.repository.EventoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Service
public class EventoService {

    private final EventoRepository repo;

    public EventoService(EventoRepository repo) {
        this.repo = repo;
    }

    public List<Evento> listar(Integer idTipo, LocalDate desde, LocalDate hasta) {
        return repo.findAll(idTipo, desde, hasta);
    }

    public Optional<Evento> buscar(Integer id) {
        return repo.findById(id);
    }

    // lo usan inscripciones: si el evento no existe, 404
    public void verificarQueExiste(Integer id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el evento " + id);
        }
    }
}
