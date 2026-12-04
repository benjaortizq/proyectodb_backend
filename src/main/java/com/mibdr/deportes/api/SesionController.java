package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Dispositivo;
import com.mibdr.deportes.data.Sesion;
import com.mibdr.deportes.service.SesionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

// las sesiones de entrenamiento con sus metricas y los dispositivos que se usaron durante
@RestController
@RequestMapping("/api")
public class SesionController  {

    private final SesionService service;

    public SesionController(SesionService service) {
        this.service = service;
    }

    public record DispositivoBody(Integer idDispositivo) {}

    // sale de la vista vw_metricas_entreno
    // duracion, ritmo, velocidad

    @GetMapping("/usuarios/{id}/sesiones")
    public List<Sesion> deUsuario(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                  @RequestParam(required = false) Integer tipo,
                                  @RequestParam(required = false) Integer evento) {
        Permisos.soloElDueno(idLogueado, id);
        return service.deUsuario(id, desde, hasta, tipo, evento);
    }

    // una sesion con los dispositivos que se usaron
    @GetMapping("/sesiones/{id}")
    public Sesion buscar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        return delLogueado(idLogueado, id);
    }

    // la sesion queda a nombre del usuario
    // quedaria entonces:
    // idTipo, idRuta, idEvento, fecha, horaInicio, horaFinalizacion, esInterior, distanciaKm,
    // bpmPromedio, calorias, idDispositivos
    // 400 si la BD rechaza algo o si trae un evento en el que no esta inscrito

    @PostMapping("/sesiones")
    @ResponseStatus(HttpStatus.CREATED)
    public Sesion crear(@UsuarioLogueado Integer idLogueado, @RequestBody Sesion sesion) {
        return service.crear(idLogueado, sesion);
    }

    // cambia todos los datos de la sesion
    @PutMapping("/sesiones/{id}")
    public ResponseEntity<Sesion> actualizar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id,
                                             @RequestBody Sesion sesion) {
        delLogueado(idLogueado, id);
        return service.actualizar(id, idLogueado, sesion).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // se borran tambien sus registros de dispositivos usados
    @DeleteMapping("/sesiones/{id}")
    public ResponseEntity<Void> eliminar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        delLogueado(idLogueado, id);
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    //
    //  dispositivos de una sesion



    @GetMapping("/sesiones/{idSesion}/dispositivos")
    public List<Dispositivo> dispositivos(@UsuarioLogueado Integer idLogueado, @PathVariable Integer idSesion) {
        delLogueado(idLogueado, idSesion);
        return service.dispositivosDe(idSesion);
    }


    // 403 si el dispositivo no es del mismo usuario,
    // 409 si ya estaba agregado
    @PostMapping("/sesiones/{idSesion}/dispositivos")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Dispositivo> agregarDispositivo(@UsuarioLogueado Integer idLogueado, @PathVariable Integer idSesion,
                                                @RequestBody DispositivoBody body) {
        delLogueado(idLogueado, idSesion);
        return service.agregarDispositivo(idSesion, idLogueado, body.idDispositivo());
    }

    // lo quita de la sesion, pero el dispositivo sigue existiendo
    @DeleteMapping("/sesiones/{idSesion}/dispositivos/{idDispositivo}")
    public ResponseEntity<Void> quitarDispositivo(@UsuarioLogueado Integer idLogueado, @PathVariable Integer idSesion,
                                                  @PathVariable Integer idDispositivo) {
        delLogueado(idLogueado, idSesion);
        return service.quitarDispositivo(idSesion, idDispositivo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // busca la sesion y revisa que sea del usuario logueado
    // 404 si no existe
    // 403 si no es del usuario
    private Sesion delLogueado(Integer idLogueado, Integer id) {
        Sesion s = service.buscar(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la sesión " + id));
        Permisos.soloElDueno(idLogueado, s.getIdUsuario());
        return s;
    }
}
