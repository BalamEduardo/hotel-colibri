package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarActivaRequest(
        @NotNull(message = "El estado activa es obligatorio") Boolean activa) {
}
