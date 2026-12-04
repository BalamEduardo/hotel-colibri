package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record CrearReservaRequest(
        @NotNull @Positive Long habitacionId,
        @NotNull @Positive Long huespedId,
        @NotNull LocalDate fechaEntrada,
        @NotNull LocalDate fechaSalida,
        @NotNull @Positive Integer numeroHuespedes) {}
