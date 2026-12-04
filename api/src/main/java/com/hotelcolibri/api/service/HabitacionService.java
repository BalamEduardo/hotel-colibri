package com.hotelcolibri.api.service;

import com.hotelcolibri.api.exception.ConflictoException;
import com.hotelcolibri.api.exception.RecursoNoEncontradoException;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.repository.HabitacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service 
@Transactional 

public class HabitacionService {

    private final HabitacionRepository habitacionRepository;

    public HabitacionService(HabitacionRepository habitacionRepository) {
        this.habitacionRepository = habitacionRepository;
    }

    @Transactional (readOnly = true)
    public List<Habitacion> listar() {
        return habitacionRepository.findAll();
    }

    @Transactional (readOnly = true)
    public Habitacion obtener(Long id) {
        return habitacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                    "No existe la habitación con id: " + id));
    }

    public Habitacion crear(Habitacion nuevo){
        if (habitacionRepository.existsByNumero(nuevo.getNumero())) {
            throw new ConflictoException(
                "Ya existe una habitación con el número: " + nuevo.getNumero());
        }
        return habitacionRepository.save(nuevo);
    }

    public Habitacion actualizar(Long id, Habitacion datos){
        Habitacion existente = obtener(id);
        boolean cambiaNumero = !existente.getNumero().equals(datos.getNumero());
        if (cambiaNumero && habitacionRepository.existsByNumero(datos.getNumero())) {
            throw new ConflictoException(
                "Ya existe una habitación con el número: " + datos.getNumero());
        }
        existente.setNumero(datos.getNumero());
        existente.setTipo(datos.getTipo());
        existente.setCapacidad(datos.getCapacidad());
        existente.setPrecioPorNoche(datos.getPrecioPorNoche());
        existente.setActiva(datos.getActiva());
        return habitacionRepository.save(existente);
    }

    public Habitacion cambiarActiva(Long id, Boolean activa){
        Habitacion existente = obtener(id);
        existente.setActiva(activa);
        return habitacionRepository.save(existente);
    }
    
}
