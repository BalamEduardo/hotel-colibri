package com.hotelcolibri.api.service;

import com.hotelcolibri.api.exception.ConflictoException;
import com.hotelcolibri.api.exception.RecursoNoEncontradoException;
import com.hotelcolibri.api.model.Huesped;
import com.hotelcolibri.api.repository.HuespedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service 
@Transactional
public class HuespedService {
    private final HuespedRepository huespedRepository;

    public HuespedService(HuespedRepository huespedRepository) {
        this.huespedRepository = huespedRepository;
    }

    @Transactional(readOnly = true)
    public List<Huesped> listar() {
        return huespedRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Huesped obtener(Long id) {
        return huespedRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                    "No existe el huesped con id: " + id));
    }

    public Huesped crear(Huesped nuevo){
        if (huespedRepository.existsByCorreo(nuevo.getCorreo())) {
            throw new ConflictoException(
                "Ya existe un huesped con el correo: " + nuevo.getCorreo());
        }
        return huespedRepository.save(nuevo);
    }

    public Huesped actualizar(Long id, Huesped datos){
        Huesped existente = obtener(id);
        boolean cambiaCorreo = !existente.getCorreo().equals(datos.getCorreo());
        if (cambiaCorreo && huespedRepository.existsByCorreo(datos.getCorreo())) {
            throw new ConflictoException(
                "Ya existe un huesped con el correo: " + datos.getCorreo());
        }
        existente.setNombre(datos.getNombre());
        existente.setCorreo(datos.getCorreo());
        existente.setTelefono(datos.getTelefono());
        return huespedRepository.save(existente);
    }
}
