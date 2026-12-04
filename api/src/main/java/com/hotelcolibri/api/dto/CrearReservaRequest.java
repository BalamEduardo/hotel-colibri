package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record CrearReservaRequest(
        @NotNull(message = "La habitación es obligatoria")
        @Positive(message = "El identificador de habitación debe ser positivo") Long habitacionId,
        @NotNull(message = "El huésped es obligatorio")
        @Positive(message = "El identificador de huésped debe ser positivo") Long huespedId,
        @NotNull(message = "La fecha de entrada es obligatoria") LocalDate fechaEntrada,
        @NotNull(message = "La fecha de salida es obligatoria") LocalDate fechaSalida,
        @NotNull(message = "El número de huéspedes es obligatorio")
        @Positive(message = "El número de huéspedes debe ser mayor que cero") Integer numeroHuespedes) {
}
