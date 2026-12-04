package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Ruta;
import com.mibdr.deportes.service.RutaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// las rutas son de todos (no tienen dueno): cualquier usuario logueado puede agregar una.
// no hay PUT ni DELETE porque la ruta no guarda quien la creo, entonces nadie
// tendria permiso de cambiarla o borrarla (eso era de administradores)
@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    private final RutaService service;

    public RutaController(RutaService service) {
        this.service = service;
    }

    // [público] filtros opcionales: ?superficie=asfalto  ?ubicacion=cartago (busca por pedazo de texto)
    @GetMapping
    public List<Ruta> listar(@RequestParam(required = false) String superficie,
                             @RequestParam(required = false) String ubicacion) {
        return service.listar(superficie, ubicacion);
    }

    // [público] trae el promedio de calificacion
    @GetMapping("/{id}")
    public ResponseEntity<Ruta> buscar(@PathVariable Integer id) {
        return service.buscar(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // [logueado] body: nombre, ubicacion, desnivel (opcional), tipoSuperficie, distanciaKm
    // 409 si el nombre ya existe, 400 si la superficie no es valida o la distancia no es positiva
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ruta crear(@UsuarioLogueado Integer idLogueado, @RequestBody Ruta ruta) {
        return service.crear(ruta);
    }
}
