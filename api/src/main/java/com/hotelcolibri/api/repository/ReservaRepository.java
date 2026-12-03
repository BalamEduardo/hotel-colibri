package com.hotelcolibri.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotelcolibri.api.model.EstadoReserva;
import com.hotelcolibri.api.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEstado(EstadoReserva estado);
    List<Reserva> findByHuesped_Id(Long huespedId);
    boolean existsByHabitacionId(Long habitacionId);

}
