package com.hotelcolibri.api.repository;

import com.hotelcolibri.api.model.Huesped;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HuespedRepository extends JpaRepository<Huesped, Long> {
    boolean existsByCorreo(String correo);
}