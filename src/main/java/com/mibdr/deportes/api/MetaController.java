package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Meta;
import com.mibdr.deportes.data.ProgresoMeta;
import com.mibdr.deportes.service.MetaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api")

public class MetaController {

    private final MetaService service;

    public MetaController(MetaService service) {
        this.service = service;
    }

    // filtros opcionales: estado=en_progreso

    @GetMapping("/usuarios/{id}/metas")
    public List<Meta> deUsuario(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id,
                                @RequestParam(required = false) String estado,
                                @RequestParam(required = false) Integer evento) {
        Permisos.soloElDueno(idLogueado, id);
        return service.deUsuario(id, estado, evento);
    }


    @GetMapping("/metas/{id}")
    public Meta buscar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        return delLogueado(idLogueado, id);
    }

    // cuanto lleva: suma sus sesiones entre fechaInicio y fechaFinalizacion
    @GetMapping("/metas/{id}/progreso")
    public ProgresoMeta progreso(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        return service.progreso(delLogueado(idLogueado, id));
    }

    // la meta queda a nombre del usuario
    // llevaria entonces:
    // descripcion, valorObjetivo, unidad (km, sesiones, minutos u horas), fechaInicio,
    // fechaFinalizacion, idEvento, estado
    @PostMapping("/metas")
    @ResponseStatus(HttpStatus.CREATED)
    public Meta crear(@UsuarioLogueado Integer idLogueado, @RequestBody Meta meta) {
        return service.crear(idLogueado, meta);
    }

    // cambia todos los datos, incluido el estado
    @PutMapping("/metas/{id}")
    public ResponseEntity<Meta> actualizar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id,
                                           @RequestBody Meta meta) {
        delLogueado(idLogueado, id);
        return service.actualizar(id, meta).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @DeleteMapping("/metas/{id}")
    public ResponseEntity<Void> eliminar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        delLogueado(idLogueado, id);
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // busca la meta y revisa que sea del usuario logueado
    // igual que los demas controllers, 404 si no existe y 403 si no es del usuario
    private Meta delLogueado(Integer idLogueado, Integer id) {
        Meta m = service.buscar(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la meta " + id));
        Permisos.soloElDueno(idLogueado, m.getIdUsuario());
        return m;
    }
}
