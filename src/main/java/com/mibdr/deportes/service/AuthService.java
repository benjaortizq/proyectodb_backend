package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Usuario;
import com.mibdr.deportes.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


// manejo del login (segun el diagrama el usuario no tiene contrasena, se entra solo con el correo):
// 1. al hacer login se busca el usuario por correo
// 2. se genera un token al azar y se guarda en memoria: token -> id del usuario
// 3. el frontend manda ese token en cada peticion, en el header  Authorization: Bearer <token>
// * los tokens viven en memoria: si se reinicia la API hay que volver a hacer login
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Integer> tokens = new ConcurrentHashMap<>();

    public AuthService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public record Sesion(String token, Usuario usuario) {}

    public Sesion login(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el correo");
        }
        Integer idUsuario = usuarios.findIdPorCorreo(correo.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "No hay ningún usuario con ese correo"));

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

    // 32 bytes al azar en base64 (sin caracteres raros para que viaje bien en el header)
    private String nuevoToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
