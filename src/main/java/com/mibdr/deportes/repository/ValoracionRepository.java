package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Valoracion;
import java.util.List;
import java.util.Optional;

public interface ValoracionRepository {
    List<Valoracion> findByRuta(Integer idRuta);
    List<Valoracion> findByUsuario(Integer idUsuario);
    Optional<Valoracion> find(Integer idUsuario, Integer idRuta);
    void guardar(Integer idUsuario, Integer idRuta, Integer calificacion, String comentario);
    boolean delete(Integer idUsuario, Integer idRuta);
}
