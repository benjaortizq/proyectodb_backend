package com.mibdr.deportes.data;
import lombok.Data;

// un dispositivo es de un solo usuario
@Data
public class Dispositivo {
    private Integer idDispositivo;
    private Integer idUsuario;
    private String tipo;
    private String marca;
    private String modelo;
    private Integer anio;
}
