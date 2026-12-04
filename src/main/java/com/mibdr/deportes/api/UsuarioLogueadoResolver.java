package com.mibdr.deportes.api;

import com.mibdr.deportes.service.AuthService;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;

// esto es lo que llena los parametros marcados con @UsuarioLogueado:
// lee el header "Authorization: Bearer <token>" y busca de quien es el token
@Component
public class UsuarioLogueadoResolver implements HandlerMethodArgumentResolver {

    private static final String PREFIJO = "Bearer ";

    private final AuthService auth;

    public UsuarioLogueadoResolver(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(UsuarioLogueado.class);
    }

    @Override
    public Integer resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                   NativeWebRequest request, WebDataBinderFactory binderFactory) {
        return tokenDe(request.getHeader(HttpHeaders.AUTHORIZATION))
                .flatMap(auth::idDelToken)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Hay que iniciar sesión"));
    }

    // saca el token del header, o vacio si no viene bien
    public static Optional<String> tokenDe(String header) {
        if (header == null || !header.startsWith(PREFIJO)) {
            return Optional.empty();
        }
        return Optional.of(header.substring(PREFIJO.length()).trim());
    }
}
