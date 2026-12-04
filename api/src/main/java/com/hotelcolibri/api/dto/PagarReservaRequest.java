package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PagarReservaRequest(
        @NotBlank(message = "La moneda es obligatoria") String moneda,
        @NotBlank(message = "El token de tarjeta es obligatorio") String tokenTarjeta) {
}
