package com.hotelcolibri.api.reservas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotelcolibri.api.reservas.model.EstadoReserva;
import com.hotelcolibri.api.reservas.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEstado(EstadoReserva estado);
    List<Reserva> findByHuespedID(Long huespedId);
    boolean existsByHabitacionId(Long habitacionId);

    
}
