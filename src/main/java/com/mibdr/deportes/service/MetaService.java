package com.mibdr.deportes.service;

import com.mibdr.deportes.data.Meta;
import com.mibdr.deportes.data.ProgresoMeta;
import com.mibdr.deportes.repository.MetaRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;


@Service
public class MetaService {

    private static final BigDecimal SESENTA = BigDecimal.valueOf(60);
    private static final BigDecimal TRES_MIL_SEISCIENTOS = BigDecimal.valueOf(3600);
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final MetaRepository repo;
    private final EventoService eventos;

    public MetaService(MetaRepository repo, EventoService eventos) {
        this.repo = repo;
        this.eventos = eventos;
    }

    public List<Meta> deUsuario(Integer idUsuario, String estado, Integer idEvento) {
        return repo.findByUsuario(idUsuario, estado, idEvento);
    }

    public Optional<Meta> buscar(Integer id) {
        return repo.findById(id);
    }

    // el evento es opcional, pero si viene tiene que existir (404).
    // un usuario puede tener varias metas para el mismo evento
    public Meta crear(Integer idUsuario, Meta meta) {
        prepararYValidar(meta);
        return repo.insert(idUsuario, meta);
    }

    public Optional<Meta> actualizar(Integer id, Meta meta) {
        prepararYValidar(meta);
        return repo.update(id, meta);
    }

    public boolean eliminar(Integer id) {
        return repo.deleteById(id);
    }

    // suma las sesiones del usuario entre fecha_inicio y fecha_finalizacion de la meta,
    // en la unidad de la meta: km, cantidad de sesiones, minutos u horas entrenadas
    public ProgresoMeta progreso(Meta meta) {
        MetaRepository.Totales t = repo.totalesEntre(meta.getIdUsuario(), meta.getFechaInicio(), meta.getFechaFinalizacion());
        BigDecimal logrado = switch (meta.getUnidad()) {
            case "km" -> t.km();
            case "sesiones" -> BigDecimal.valueOf(t.sesiones());
            case "minutos" -> t.segundos().divide(SESENTA, 2, RoundingMode.HALF_UP);
            case "horas" -> t.segundos().divide(TRES_MIL_SEISCIENTOS, 2, RoundingMode.HALF_UP);
            default -> BigDecimal.ZERO;
        };
        BigDecimal porcentaje = logrado.multiply(CIEN).divide(meta.getValorObjetivo(), 1, RoundingMode.HALF_UP);
        return new ProgresoMeta(meta.getIdMeta(), meta.getUnidad(), meta.getValorObjetivo(),
                logrado.setScale(2, RoundingMode.HALF_UP), porcentaje, t.sesiones());
    }

    // si no mandan estado arranca en pendiente (igual que el default de la tabla)
    private void prepararYValidar(Meta meta) {
        if (meta.getEstado() == null || meta.getEstado().isBlank()) {
            meta.setEstado("pendiente");
        }
        if (meta.getIdEvento() != null) {
            eventos.verificarQueExiste(meta.getIdEvento());
        }
    }
}
