package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Inscripcion;
import com.mibdr.deportes.service.InscripcionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// inscripciones a eventos (relacion "inscribe")
@RestController
@RequestMapping("/api")
public class InscripcionController {

    private final InscripcionService service;

    public InscripcionController(InscripcionService service) {
        this.service = service;
    }

    // [público] inscritos de un evento. con ?orden=posicion sale como tabla de resultados
    @GetMapping("/eventos/{idEvento}/inscripciones")
    public List<Inscripcion> deEvento(@PathVariable Integer idEvento,
                                      @RequestParam(required = false) String orden) {
        return service.deEvento(idEvento, "posicion".equals(orden));
    }

    // [dueño] los eventos en los que esta inscrito
    @GetMapping("/usuarios/{id}/inscripciones")
    public List<Inscripcion> deUsuario(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        Permisos.soloElDueno(idLogueado, id);
        return service.deUsuario(id);
    }

    // [logueado] inscribirse (se inscribe el usuario del token). body: { "dorsal": 123 }
    // 409 si ya estaba inscrito o si el dorsal ya lo tiene otro
    @PostMapping("/eventos/{idEvento}/inscripciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Inscripcion inscribir(@UsuarioLogueado Integer idLogueado, @PathVariable Integer idEvento,
                                 @RequestBody Inscripcion body) {
        return service.inscribir(idLogueado, idEvento, body.getDorsal());
    }

    // [dueño] el usuario carga su propio resultado. body: { "tiempo": "01:52:30", "posicion": 214 }
    // los dos son opcionales: el que no venga se queda como estaba
    @PatchMapping("/eventos/{idEvento}/inscripciones/{idUsuario}")
    public ResponseEntity<Inscripcion> cargarResultado(@UsuarioLogueado Integer idLogueado,
                                                       @PathVariable Integer idEvento, @PathVariable Integer idUsuario,
                                                       @RequestBody Inscripcion body) {
        Permisos.soloElDueno(idLogueado, idUsuario);
        return service.cargarResultado(idUsuario, idEvento, body.getTiempo(), body.getPosicion())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // [dueño] desinscribirse
    @DeleteMapping("/eventos/{idEvento}/inscripciones/{idUsuario}")
    public ResponseEntity<Void> desinscribir(@UsuarioLogueado Integer idLogueado,
                                             @PathVariable Integer idEvento, @PathVariable Integer idUsuario) {
        Permisos.soloElDueno(idLogueado, idUsuario);
        return service.desinscribir(idUsuario, idEvento)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
