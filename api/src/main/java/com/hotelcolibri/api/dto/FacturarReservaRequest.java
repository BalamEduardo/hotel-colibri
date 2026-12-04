package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotBlank;

public record FacturarReservaRequest(@NotBlank String rfc, @NotBlank String razonSocial) {}
