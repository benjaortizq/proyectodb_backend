package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Inscripcion;
import java.util.List;
import java.util.Optional;

public interface InscripcionRepository {
    List<Inscripcion> findByEvento(Integer idEvento, boolean ordenarPorPosicion);
    List<Inscripcion> findByUsuario(Integer idUsuario);
    Optional<Inscripcion> find(Integer idUsuario, Integer idEvento);
    void insert(Integer idUsuario, Integer idEvento, Integer dorsal);
    boolean updateResultado(Integer idUsuario, Integer idEvento, String tiempo, Integer posicion);
    boolean delete(Integer idUsuario, Integer idEvento);
}
