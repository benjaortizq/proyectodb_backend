package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Dispositivo;
import com.mibdr.deportes.service.DispositivoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DispositivoController {

    private final DispositivoService service;

    public DispositivoController(DispositivoService service){
        this.service = service;
    }

    // los dispositivos del usuario
    @GetMapping("/usuarios/{id}/dispositivos")
    public List<Dispositivo> deUsuario(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        Permisos.soloElDueno(idLogueado, id);
        return service.deUsuario(id);
    }

    // [dueño]
    @GetMapping("/dispositivos/{id}")
    public Dispositivo buscar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        return delLogueado(idLogueado, id);
    }

    // el dispositivo queda a nombre del usuario del token.
    // quedaria entonces: tipo, marca, modelo, anio. 400 si el tipo no es valido
    @PostMapping("/dispositivos")
    @ResponseStatus(HttpStatus.CREATED)
    public Dispositivo crear(@UsuarioLogueado Integer idLogueado, @RequestBody Dispositivo dispositivo) {
        return service.crear(idLogueado, dispositivo);
    }

    // [dueño] cambia tipo, marca, modelo y anio
    @PutMapping("/dispositivos/{id}")
    public ResponseEntity<Dispositivo> actualizar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id,
                                                  @RequestBody Dispositivo dispositivo) {
        delLogueado(idLogueado, id);
        return service.actualizar(id, dispositivo).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // [dueño] se quita de las sesiones donde se uso, pero las sesiones quedan
    @DeleteMapping("/dispositivos/{id}")
    public ResponseEntity<Void> eliminar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        delLogueado(idLogueado, id);
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // busca el dispositivo  y revisa que sea del usuario logueado
    // 404 si no encuentra el disposisivo y 403 si no es del usuario
    private Dispositivo delLogueado(Integer idLogueado, Integer id) {
        Dispositivo d = service.buscar(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el dispositivo " + id));
        Permisos.soloElDueno(idLogueado, d.getIdUsuario());
        return d;
    }
}


