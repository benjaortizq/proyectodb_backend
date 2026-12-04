package com.mibdr.deportes.repository;

import com.mibdr.deportes.data.Meta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MetaRepository {
    List<Meta> findByUsuario(Integer idUsuario, String estado, Integer idEvento);
    Optional<Meta> findById(Integer id);
    Meta insert(Integer idUsuario, Meta meta);
    Optional<Meta> update(Integer id, Meta meta);
    boolean deleteById(Integer id);

    // totales de las sesiones del usuario entre dos fechas (para el progreso de una meta)
    record Totales(Integer sesiones, BigDecimal km, BigDecimal segundos) {}
    Totales totalesEntre(Integer idUsuario, LocalDate desde, LocalDate hasta);
}
