package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Evento;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EventoRepository {
    List<Evento> findAll(Integer idTipo, LocalDate desde, LocalDate hasta);
    Optional<Evento> findById(Integer id);
    boolean existsById(Integer id);
}
