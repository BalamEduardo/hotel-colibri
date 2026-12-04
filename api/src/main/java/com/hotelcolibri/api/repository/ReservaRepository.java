package com.hotelcolibri.api.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotelcolibri.api.model.EstadoReserva;
import com.hotelcolibri.api.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEstado(EstadoReserva estado);
    List<Reserva> findByHuesped_Id(Long huespedId);
    boolean existsByHabitacionId(Long habitacionId);
    List<Reserva> findByEstadoAndHuesped_Id(EstadoReserva estado, Long huespedId);

    boolean existsByHabitacion_IdAndEstadoNotAndFechaEntradaLessThanAndFechaSalidaGreaterThan(
            Long habitacionId, EstadoReserva estado, LocalDate salida, LocalDate entrada);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reserva r where r.id = :id")
    Optional<Reserva> buscarParaActualizar(@Param("id") Long id);

}
