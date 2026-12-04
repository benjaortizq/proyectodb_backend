package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Valoracion;
import com.mibdr.deportes.service.ValoracionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// valoraciones de rutas (relacion "valora" entre usuario y ruta)
@RestController
@RequestMapping("/api")
public class ValoracionController {

    private final ValoracionService service;

    public ValoracionController(ValoracionService service) {
        this.service = service;
    }

    // [público] lo que opina la gente de una ruta, las mas recientes primero
    @GetMapping("/rutas/{idRuta}/valoraciones")
    public List<Valoracion> deRuta(@PathVariable Integer idRuta) {
        return service.deRuta(idRuta);
    }

    // [público] todas las rutas que ha calificado un usuario
    @GetMapping("/usuarios/{id}/valoraciones")
    public List<Valoracion> deUsuario(@PathVariable Integer id) {
        return service.deUsuario(id);
    }

    // [dueño] calificar o cambiar la calificacion. body: calificacion (1 a 5), comentario (opcional)
    // se usa PUT y no POST porque sirve igual para crear que para actualizar
    @PutMapping("/rutas/{idRuta}/valoraciones/{idUsuario}")
    public Valoracion guardar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer idRuta,
                              @PathVariable Integer idUsuario, @RequestBody Valoracion valoracion) {
        Permisos.soloElDueno(idLogueado, idUsuario);
        return service.guardar(idUsuario, idRuta, valoracion);
    }

    // [dueño] borrar su calificacion
    @DeleteMapping("/rutas/{idRuta}/valoraciones/{idUsuario}")
    public ResponseEntity<Void> eliminar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer idRuta,
                                         @PathVariable Integer idUsuario) {
        Permisos.soloElDueno(idLogueado, idUsuario);
        return service.eliminar(idUsuario, idRuta)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
