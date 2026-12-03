package com.mibdr.deportes.service;

import com.mibdr.deportes.data.TipoActividad;
import com.mibdr.deportes.repository.TipoActividadRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
public class TipoActividadService {

    private final TipoActividadRepository repo;

    public TipoActividadService(TipoActividadRepository repo) {
        this.repo = repo;
    }

    public List<TipoActividad> listar(){
        return repo.findAll();
    }

    public Optional<TipoActividad> buscar(Integer id){
        return repo.findById(id);
    }

    public TipoActividad crear(TipoActividad tipoActividad){
        return repo.insert(tipoActividad);
    }

    public Optional<TipoActividad> actualizar(Integer id, TipoActividad tipoActividad){
        return repo.update(id, tipoActividad);
    }

    public boolean eliminar(Integer id){
        return repo.deleteById(id);
    }

}
