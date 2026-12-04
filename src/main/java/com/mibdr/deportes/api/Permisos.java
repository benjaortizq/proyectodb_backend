package com.mibdr.deportes.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

// reglas de "quien puede tocar que"
public final class Permisos {

    private Permisos() {
    }

    // [dueño]: el usuario logueado solo puede ver o cambiar sus propias cosas -> si no, 403
    public static void soloElDueno(Integer idLogueado, Integer idDueno) {
        if (!Objects.equals(idLogueado, idDueno)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puede ver o cambiar sus propios datos");
        }
    }
}
