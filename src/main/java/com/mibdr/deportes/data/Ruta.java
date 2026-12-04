package com.mibdr.deportes.data;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class Ruta {
    private Integer idRuta;               // lo pone la BD (SERIAL)
    private String nombre;
    private String ubicacion;
    private Integer desnivel;             // en metros, si no se manda queda en 0 (plana)
    private String tipoSuperficie;        // asfalto, tierra, pista o arena
    private BigDecimal distanciaKm;

    // solo lectura, se calculan con las valoraciones
    private BigDecimal calificacionPromedio;   // null si nadie la ha calificado
    private Integer cantidadValoraciones;
}
