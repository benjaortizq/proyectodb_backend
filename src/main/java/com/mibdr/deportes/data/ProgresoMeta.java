package com.mibdr.deportes.data;


import java.math.BigDecimal;


// para llevar la cuenta de lo que lleva el usuario con la meta, desde fecha inicio hasta fecha fin
public record ProgresoMeta(Integer idMeta,
                           String unidad, // puede ser min, km, min, h
                           BigDecimal valorObjetivo,
                           BigDecimal logrado,
                           BigDecimal porcentaje,
                           Integer sesionesEnElPeriodo) {
}
