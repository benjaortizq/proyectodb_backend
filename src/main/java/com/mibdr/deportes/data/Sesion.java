package com.mibdr.deportes.data;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


// donde se guarda la mayoria de los datos, toodo lo de una sesion
//


@Data
public class Sesion  {
    private Integer idSesion;          // lo pone la BD , (SERIAL)
    private Integer idUsuario;
    private Integer idTipo;
    private String tipoActividad;      // solo lectura, nombre del tipo
    private Integer idRuta;
    private String ruta;               // solo lectura, nombre de la ruta
    private Integer idEvento;
    private String evento;             // solo lectura, nombre del evento
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFinalizacion;
    private Boolean esInterior;
    private BigDecimal distanciaKm;
    private Integer bpmPromedio;       // opcional
    private Integer calorias;          // opcional

    // solo lectura, se calculan en la vista no hace falta guardarlo en la tabl
    private String duracion;
    private String ritmoPorKm;
    private BigDecimal velocidadKmh;

    // (GET /api/sesiones/{id})
    // los dispositivos que uso
    private List<Dispositivo> dispositivos;

    // igual que usuario, seria solo write, se recibe pero nunca sale en las respuestas
    // pq ya viene dispositivos en las respuestas con los datos de c/u
    // todos ids de dispositivos que se usaron en vez de registrarlos 1 por 1
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Integer> idDispositivos;
}
