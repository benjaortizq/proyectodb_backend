package com.mibdr.deportes.service;

import com.mibdr.deportes.data.TipoActividad;
import com.mibdr.deportes.service.TipoActividadService;
import com.mibdr.deportes.repository.TipoActividadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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


}
