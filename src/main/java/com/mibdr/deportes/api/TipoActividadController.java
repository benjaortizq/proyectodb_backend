package com.mibdr.deportes.api;

import com.mibdr.deportes.data.TipoActividad;
import com.mibdr.deportes.service.TipoActividadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tipoactividad")
public class TipoActividadController {

    private final TipoActividadService service;

    public TipoActividadController(TipoActividadService service) {
        this .service = service;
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

}
