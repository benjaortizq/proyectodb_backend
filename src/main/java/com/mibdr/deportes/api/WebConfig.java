package com.mibdr.deportes.api;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UsuarioLogueadoResolver usuarioLogueadoResolver;

    public WebConfig(UsuarioLogueadoResolver usuarioLogueadoResolver) {
        this.usuarioLogueadoResolver = usuarioLogueadoResolver;
    }

    // registra el que llena los parametros @UsuarioLogueado
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(usuarioLogueadoResolver);
    }

    // CORS: deja que el frontend (que corre en otro puerto, ej. localhost:5173) llame a la API.
    // el login va por header y no por cookies, por eso se puede abrir a cualquier origen
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }
}
