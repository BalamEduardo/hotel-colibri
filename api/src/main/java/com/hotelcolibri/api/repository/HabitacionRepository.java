package com.hotelcolibri.api.repository;

import com.hotelcolibri.api.model.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;
import com.hotelcolibri.api.model.EstadoReserva;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {
    Optional<Habitacion> findByNumero(String numero);
    boolean existsByNumero(String numero);
    List<Habitacion> findByActivaTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from Habitacion h where h.id = :id")
    Optional<Habitacion> buscarParaActualizar(@Param("id") Long id);

    @Query("""
            select h from Habitacion h
            where h.activa = true and h.capacidad >= :cantidad
            and not exists (select r.id from Reserva r
                where r.habitacion = h and r.estado <> :cancelada
                and r.fechaEntrada < :salida and r.fechaSalida > :entrada)
            order by h.numero
            """)
    List<Habitacion> buscarDisponibles(@Param("entrada") LocalDate entrada,
            @Param("salida") LocalDate salida, @Param("cantidad") Integer cantidad,
            @Param("cancelada") EstadoReserva cancelada);
}
