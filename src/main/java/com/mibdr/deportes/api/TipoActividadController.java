package com.mibdr.deportes.api;

import com.mibdr.deportes.data.TipoActividad;
import com.mibdr.deportes.service.TipoActividadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-actividad")
public class TipoActividadController {

    private final TipoActividadService service;

    public TipoActividadController(TipoActividadService service) {
        this.service = service;
    }

    @GetMapping
    public List<TipoActividad> listar(){
        return service.listar();
    }

    // buscamos un tipo de actividad por su id y no todos en general
    @GetMapping("/{id}")
    public ResponseEntity<TipoActividad> buscar(@PathVariable Integer id) {
        return service.buscar(id).map(ResponseEntity::ok) // si encontramos algo devuelve 200 con la respuesta y sino 404
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // el body trae idTipo, nombre y descripcion. 409 si el id o el nombre ya existen
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TipoActividad crear(@RequestBody TipoActividad tipoActividad) {
        return service.crear(tipoActividad);
    }

    // cambia nombre y descripcion, el id se queda igual (si el body trae otro id se ignora)
    @PutMapping("/{id}")
    public ResponseEntity<TipoActividad> actualizar(@PathVariable Integer id, @RequestBody TipoActividad tipoActividad) {
        return service.actualizar(id, tipoActividad).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 204 si se borro, 404 si no existe, 409 si hay eventos o sesiones de ese tipo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

}
