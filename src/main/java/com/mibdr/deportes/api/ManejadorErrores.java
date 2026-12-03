package com.mibdr.deportes.api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.sql.SQLException;

// aqui caen los errores de todos los controllers.
// cuando la BD rechaza algo (check, unique, foreign key, not null) Spring tira
// una DataIntegrityViolationException y aqui la convertimos en una respuesta HTTP
@RestControllerAdvice
public class ManejadorErrores {

    // codigos de error de postgres (SQLState)
    private static final String NOT_NULL = "23502";
    private static final String CHECK = "23514";

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException ex) {
        Throwable causa = ex.getMostSpecificCause();
        String estadoSql = causa instanceof SQLException sql ? sql.getSQLState() : null;

        // dato invalido (ej. fecha de nacimiento en el futuro, campo vacio) -> 400
        // choque con otros datos (correo repetido, borrar algo que otros usan) -> 409
        HttpStatus status = NOT_NULL.equals(estadoSql) || CHECK.equals(estadoSql)
                ? HttpStatus.BAD_REQUEST
                : HttpStatus.CONFLICT;

        return ProblemDetail.forStatusAndDetail(status, primeraLinea(causa.getMessage()));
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
