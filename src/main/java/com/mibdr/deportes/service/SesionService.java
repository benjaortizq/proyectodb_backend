package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Dispositivo;
import com.mibdr.deportes.data.Sesion;
import com.mibdr.deportes.repository.InscripcionRepository;
import com.mibdr.deportes.repository.SesionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Service
public class SesionService {

    private final SesionRepository repo;
    private final DispositivoService dispositivos;
    private final EventoService eventos;
    private final InscripcionRepository inscripciones;

    public SesionService(SesionRepository repo, DispositivoService dispositivos,
                         EventoService eventos, InscripcionRepository inscripciones) {
        this.repo = repo;
        this.dispositivos = dispositivos;
        this.eventos = eventos;
        this.inscripciones = inscripciones;
    }

    public List<Sesion> deUsuario(Integer idUsuario, LocalDate desde, LocalDate hasta, Integer idTipo, Integer idEvento) {
        return repo.findByUsuario(idUsuario, desde, hasta, idTipo, idEvento);
    }

    // el detalle trae tambien los dispositivos que se usaron
    public Optional<Sesion> buscar(Integer id) {
        Optional<Sesion> sesion = repo.findById(id);
        sesion.ifPresent(s -> s.setDispositivos(repo.findDispositivos(id)));
        return sesion;
    }

    // @Transactional: la sesion y sus dispositivos se guardan juntos. si un dispositivo falla
    // (no existe o no es suyo), tampoco queda guardada la sesion
    @Transactional
    public Sesion crear(Integer idUsuario, Sesion sesion) {
        prepararYValidar(idUsuario, sesion);
        Integer id = repo.insert(idUsuario, sesion);
        if (sesion.getIdDispositivos() != null) {
            for (Integer idDispositivo : sesion.getIdDispositivos()) {
                dispositivos.verificarQueEsDe(idDispositivo, idUsuario);
                repo.agregarDispositivo(id, idDispositivo);
            }
        }
        return buscar(id).orElseThrow();
    }

    // cambia todos los datos de la sesion (los dispositivos se manejan aparte)
    public Optional<Sesion> actualizar(Integer id, Integer idUsuario, Sesion sesion) {
        prepararYValidar(idUsuario, sesion);
        if (!repo.update(id, sesion)) {
            return Optional.empty();
        }
        return buscar(id);
    }

    public boolean eliminar(Integer id) {
        return repo.deleteById(id);
    }

    public List<Dispositivo> dispositivosDe(Integer idSesion) {
        return repo.findDispositivos(idSesion);
    }

    // el dispositivo tiene que ser del mismo usuario de la sesion (la BD no lo revisa)
    public List<Dispositivo> agregarDispositivo(Integer idSesion, Integer idUsuario, Integer idDispositivo) {
        if (idDispositivo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta idDispositivo");
        }
        dispositivos.verificarQueEsDe(idDispositivo, idUsuario);
        repo.agregarDispositivo(idSesion, idDispositivo);
        return repo.findDispositivos(idSesion);
    }

    public boolean quitarDispositivo(Integer idSesion, Integer idDispositivo) {
        return repo.quitarDispositivo(idSesion, idDispositivo);
    }

    // lo que la BD no puede revisar sola:
    // * si no mandan esInterior se toma como exterior (igual que el default de la tabla)
    // * si la sesion dice que fue en un evento, el evento tiene que existir (404)
    //   y el usuario tiene que estar inscrito en el (400)
    // lo demas (horas, ruta segun interior/exterior, distancia, bpm) lo frena la BD con sus checks -> 400
    private void prepararYValidar(Integer idUsuario, Sesion sesion) {
        if (sesion.getEsInterior() == null) {
            sesion.setEsInterior(false);
        }
        if (sesion.getIdEvento() != null) {
            eventos.verificarQueExiste(sesion.getIdEvento());
            if (inscripciones.find(idUsuario, sesion.getIdEvento()).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "No está inscrito en el evento " + sesion.getIdEvento());
            }
        }
    }
}

