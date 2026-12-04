package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Dispositivo;
import com.mibdr.deportes.data.Sesion;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SesionRepository {
    List<Sesion> findByUsuario(Integer idUsuario, LocalDate desde, LocalDate hasta, Integer idTipo, Integer idEvento);
    Optional<Sesion> findById(Integer id);
    Integer insert(Integer idUsuario, Sesion sesion);
    boolean update(Integer id, Sesion sesion);
    boolean deleteById(Integer id);

    // dispositivos usados en una sesion (tabla sesionXdispositivo, relacion "usa")
    List<Dispositivo> findDispositivos(Integer idSesion);
    void agregarDispositivo(Integer idSesion, Integer idDispositivo);
    boolean quitarDispositivo(Integer idSesion, Integer idDispositivo);
}
