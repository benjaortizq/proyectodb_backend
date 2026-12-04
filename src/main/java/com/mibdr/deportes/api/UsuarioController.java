package com.mibdr.deportes.api;

import com.mibdr.deportes.data.Usuario;
import com.mibdr.deportes.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// no hay "listar todos los usuarios": eso era de administradores, y ademas
// dejaria ver los correos de todo el mundo
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // [público] registrarse. body: nombreCompleto, correo, fechaNacimiento, contrasena
    // 409 si el correo ya existe, 400 si la fecha de nacimiento no es antes de hoy
    // o si la contrasena tiene menos de 6 caracteres
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@RequestBody Usuario usuario) {
        return service.crear(usuario);
    }

    // [dueño] ver su perfil
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        Permisos.soloElDueno(idLogueado, id);
        return service.buscar(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // [dueño] cambia nombreCompleto, correo y fechaNacimiento.
    // si el body trae "contrasena" tambien la cambia (si no, se queda la misma)
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@UsuarioLogueado Integer idLogueado,
                                              @PathVariable Integer id, @RequestBody Usuario usuario) {
        Permisos.soloElDueno(idLogueado, id);
        return service.actualizar(id, usuario).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // [dueño] borrar la cuenta: se borra en cascada todo lo del usuario y se cierra su sesion
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@UsuarioLogueado Integer idLogueado, @PathVariable Integer id) {
        Permisos.soloElDueno(idLogueado, id);
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
