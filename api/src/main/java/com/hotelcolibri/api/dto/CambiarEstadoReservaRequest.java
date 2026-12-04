package com.hotelcolibri.api.dto;

import com.hotelcolibri.api.model.EstadoReserva;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoReservaRequest(
        @NotNull(message = "El estado es obligatorio") EstadoReserva estado) {
}
