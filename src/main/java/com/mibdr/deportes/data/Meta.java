package com.mibdr.deportes.data;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class Meta {
    private Integer idMeta;
    private Integer idUsuario;
    private Integer idEvento;          // opcional
    private String evento;             // solo lectura, nombre del evento
    private String descripcion;
    private BigDecimal valorObjetivo;  //  100km o  12 sesiones por ejemplo
    private String unidad;             // km, sesiones, min,  horas
    private LocalDate fechaInicio;
    private LocalDate fechaFinalizacion;
    private String estado;             // pendiente, en_progreso, cumplida, abandonada
}

