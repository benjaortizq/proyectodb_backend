package com.mibdr.deportes.data;

// lo minimo para revisar un login: de quien es el correo y su hash de contrasena.
// solo se usa dentro de la API, nunca se manda al frontend
public record Credenciales(Integer idUsuario, String contrasenaHash) {
}
