package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Ruta;
import java.util.List;
import java.util.Optional;

public interface RutaRepository {
    List<Ruta> findAll(String superficie, String ubicacion);
    Optional<Ruta> findById(Integer id);
    boolean existsById(Integer id);
    Integer insert(Ruta ruta);
}
