package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Dispositivo;
import java.util.List;
import java.util.Optional;

public interface DispositivoRepository {
    List<Dispositivo> findByUsuario(Integer idUsuario);
    Optional<Dispositivo> findById(Integer id);
    Dispositivo insert(Integer idUsuario, Dispositivo dispositivo);
    Optional<Dispositivo> update(Integer id, Dispositivo dispositivo);
    boolean deleteById(Integer id);
}
