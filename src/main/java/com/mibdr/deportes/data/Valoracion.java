package com.mibdr.deportes.data;

import lombok.Data;
import java.time.LocalDate;

// calificacion de un usuario a una ruta (tabla valoracion_ruta)
@Data
public class Valoracion {
    private Integer idUsuario;
    private String nombreUsuario;   // solo lectura, para mostrar quien califico
    private Integer idRuta;
    private String nombreRuta;      // solo lectura
    private Integer calificacion;   // de 1 a 5
    private String comentario;      // opcional
    private LocalDate fecha;        // la pone la BD (el dia que se califico o se cambio)
}
