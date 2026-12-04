package com.mibdr.deportes.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// se le pone a un parametro Integer de un endpoint para pedir login:
//
//     public Algo crear(@UsuarioLogueado Integer idLogueado, ...)
//
// Spring llena el parametro con el id del usuario dueno del token.
// si no viene token o no sirve, responde 401 y el metodo ni se ejecuta.
// los endpoints que NO tienen este parametro son publicos.
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface UsuarioLogueado {
}
