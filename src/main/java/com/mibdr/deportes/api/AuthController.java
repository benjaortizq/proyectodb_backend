package com.mibdr.deportes.api;

import com.mibdr.deportes.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// para registrarse se usa POST /api/usuarios (esta en UsuarioController)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public record LoginBody(String correo) {}

    // [público] body: { "correo": "..." }  (el usuario no tiene contrasena)
    // responde { "token": "...", "usuario": {...} } o 401 si no hay usuario con ese correo
    @PostMapping("/login")
    public AuthService.Sesion login(@RequestBody LoginBody body) {
        return auth.login(body.correo());
    }

    // [logueado] invalida el token que viene en el header
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@UsuarioLogueado Integer idLogueado,
                                       @RequestHeader(HttpHeaders.AUTHORIZATION) String header) {
        UsuarioLogueadoResolver.tokenDe(header).ifPresent(auth::logout);
        return ResponseEntity.noContent().build();
    }
}
