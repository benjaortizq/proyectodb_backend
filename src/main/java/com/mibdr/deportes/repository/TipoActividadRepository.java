package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.TipoActividad;
import java.util.List;
import java.util.Optional;

public interface TipoActividadRepository {
    Optional<TipoActividad> findById(Integer id);
    List<TipoActividad> findAll();
    TipoActividad insert(TipoActividad tipoActividad);
    Optional<TipoActividad> update(Integer id, TipoActividad tipoActividad);
    boolean deleteById(Integer id);
}
