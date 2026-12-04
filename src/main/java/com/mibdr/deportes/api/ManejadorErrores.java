package com.mibdr.deportes.api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import java.sql.SQLException;

// aqui caen los errores de todos los controllers.
// todas las respuestas de error tienen la misma forma: { "status": 409, "title": "Conflict", "detail": "..." }
@RestControllerAdvice
public class ManejadorErrores {

    // codigos de error de postgres (SQLState)
    private static final String NOT_NULL = "23502";
    private static final String CHECK = "23514";
    private static final String DATO_INVALIDO = "22";   // toda la clase 22: formato malo, ej. un tiempo "abc"

    // cuando la BD rechaza algo (check, unique, foreign key, not null) Spring tira
    // una DataIntegrityViolationException y aqui la convertimos en una respuesta HTTP
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> integridad(DataIntegrityViolationException ex) {
        Throwable causa = ex.getMostSpecificCause();
        String estadoSql = causa instanceof SQLException sql && sql.getSQLState() != null ? sql.getSQLState() : "";

        // dato invalido (ej. fecha de nacimiento en el futuro, campo vacio) -> 400
        // choque con otros datos (correo repetido, borrar algo que otros usan) -> 409
        boolean datoInvalido = estadoSql.equals(NOT_NULL) || estadoSql.equals(CHECK) || estadoSql.startsWith(DATO_INVALIDO);
        HttpStatus status = datoInvalido ? HttpStatus.BAD_REQUEST : HttpStatus.CONFLICT;

        return ResponseEntity.status(status)
                .body(ProblemDetail.forStatusAndDetail(status, primeraLinea(causa.getMessage())));
    }

    // los errores que tira la API a proposito (401 sin login, 403 no es suyo, 404 no existe...)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> estado(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getBody());
    }

    // postgres manda el error en varias lineas (la segunda trae la fila completa),
    // con la primera basta, ahi viene el nombre del constraint que fallo
    private static String primeraLinea(String mensaje) {
        if (mensaje == null) {
            return "La base de datos rechazó la operación";
        }
        int salto = mensaje.indexOf('\n');
        return salto == -1 ? mensaje : mensaje.substring(0, salto);
    }
}
