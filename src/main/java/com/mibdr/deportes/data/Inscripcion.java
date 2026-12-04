package com.mibdr.deportes.data;

import lombok.Data;
import java.time.LocalDate;

// inscripcion de un usuario a un evento (relacion "inscribe")
@Data
public class Inscripcion {
    private Integer idUsuario;
    private String nombreUsuario;   // solo lectura
    private Integer idEvento;
    private String nombreEvento;    // solo lectura
    private LocalDate fechaEvento;  // solo lectura
    private Integer dorsal;         // el numero que lleva el corredor, unico dentro del evento
    private String tiempo;          // duracion "HH:MM:SS" (en la BD es INTERVAL), null si no ha corrido
    private Integer posicion;       // null si no ha corrido
}
