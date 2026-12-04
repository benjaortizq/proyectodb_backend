package com.mibdr.deportes.data;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    // WRITE_ONLY: se puede mandar en el body (registro o cambio de contrasena)
    // pero nunca sale en las respuestas. En la BD se guarda solo el hash
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String contrasena;
}
