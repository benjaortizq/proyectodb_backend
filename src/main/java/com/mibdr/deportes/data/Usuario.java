package com.mibdr.deportes.data;

import lombok.Data;
import java.time.LocalDate;

// las fechas viajan en el JSON como "2001-07-30"
@Data
public class Usuario {
    private Integer idUsuario;        // lo pone la BD (SERIAL)
    private String nombreCompleto;
    private String correo;
    private LocalDate fechaRegistro;  // lo pone la BD (default CURRENT_DATE)
    private LocalDate fechaNacimiento;
}
