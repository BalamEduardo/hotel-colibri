package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PagarReservaRequest(@NotBlank String moneda, @NotBlank String tokenTarjeta) {}
