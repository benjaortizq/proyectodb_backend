package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Ruta;
import com.mibdr.deportes.repository.RutaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;


@Service
public class RutaService {

    private final RutaRepository repo;

    public RutaService(RutaRepository repo) {
        this.repo = repo;
    }

    public List<Ruta> listar(String superficie, String ubicacion) {
        return repo.findAll(superficie, ubicacion);
    }

    public Optional<Ruta> buscar(Integer id) {
        return repo.findById(id);
    }

    // lo usan valoraciones: si la ruta no existe, 404
    public void verificarQueExiste(Integer id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la ruta " + id);
        }
    }

    // si no mandan desnivel se toma como plana (0), igual que el default de la tabla
    public Ruta crear(Ruta ruta) {
        if (ruta.getDesnivel() == null) {
            ruta.setDesnivel(0);
        }
        Integer id = repo.insert(ruta);
        return repo.findById(id).orElseThrow();
    }
}
