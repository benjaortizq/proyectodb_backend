package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Usuario;
import com.mibdr.deportes.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


// manejo del login:
// 1. las contrasenas se guardan con BCrypt (un hash que no se puede "descifrar", solo comparar)
// 2. al hacer login se genera un token al azar y se guarda en memoria: token -> id del usuario
// 3. el frontend manda ese token en cada peticion, en el header  Authorization: Bearer <token>
// * los tokens viven en memoria: si se reinicia la API hay que volver a hacer login
@Service
public class AuthService {

    public static final int LARGO_MINIMO_CONTRASENA = 6;

    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Integer> tokens = new ConcurrentHashMap<>();

    public AuthService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public record Sesion(String token, Usuario usuario) {}

    // si el correo no existe o la contrasena no coincide se responde lo mismo,
    // asi no se puede averiguar que correos estan registrados
    public Sesion login(String correo, String contrasena) {
        if (correo == null || contrasena == null) {
            throw credencialesInvalidas();
        }
        Integer idUsuario = usuarios.findCredenciales(correo)
                .filter(c -> encoder.matches(contrasena, c.contrasenaHash()))
                .map(c -> c.idUsuario())
                .orElseThrow(AuthService::credencialesInvalidas);

        String token = nuevoToken();
        tokens.put(token, idUsuario);
        return new Sesion(token, usuarios.findById(idUsuario).orElseThrow());
    }

    public void logout(String token) {
        tokens.remove(token);
    }

    // cuando se borra un usuario se le cierran todas las sesiones
    public void cerrarSesionesDe(Integer idUsuario) {
        tokens.values().removeIf(idUsuario::equals);
    }

    public Optional<Integer> idDelToken(String token) {
        return Optional.ofNullable(tokens.get(token));
    }

    public String hashear(String contrasena) {
        if (contrasena == null || contrasena.length() < LARGO_MINIMO_CONTRASENA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos " + LARGO_MINIMO_CONTRASENA + " caracteres");
        }
        return encoder.encode(contrasena);
    }

    // 32 bytes al azar en base64 (sin caracteres raros para que viaje bien en el header)
    private String nuevoToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static ResponseStatusException credencialesInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
    }
}
