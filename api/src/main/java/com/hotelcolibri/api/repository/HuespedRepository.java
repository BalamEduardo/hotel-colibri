package com.hotelcolibri.api.repository;

import com.hotelcolibri.api.model.Huesped;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HuespedRepository extends JpaRepository<Huesped, Long> {
    Optional<Huesped> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
}