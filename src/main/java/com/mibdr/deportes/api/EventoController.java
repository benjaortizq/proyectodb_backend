package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Evento;
import com.mibdr.deportes.service.EventoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

// los eventos son datos generales del sistema: se cargan con el script de datos.
// los usuarios finales solo los consultan y se inscriben (ver InscripcionController),
// por eso aqui no hay POST, PUT ni DELETE
@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService service;

    public EventoController(EventoService service) {
        this.service = service;
    }

    // [público] filtros opcionales: ?tipo=1  ?desde=2026-01-01  ?hasta=2026-12-31
    @GetMapping
    public List<Evento> listar(@RequestParam(required = false) Integer tipo,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.listar(tipo, desde, hasta);
    }

    // [público]
    @GetMapping("/{id}")
    public ResponseEntity<Evento> buscar(@PathVariable Integer id) {
        return service.buscar(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
