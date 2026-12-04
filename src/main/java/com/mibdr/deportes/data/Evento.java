package com.mibdr.deportes.data;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

// las horas viajan en el JSON como "06:00:00"
@Data
public class Evento {
    private Integer idEvento;
    private Integer idTipo;
    private String tipoActividad;      // nombre del tipo, ej. "running"
    private String nombre;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaCierre;
    private String ubicacion;
    private Integer cantidadInscritos; // solo lectura
}
