package com.hotelcolibri.api.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarActivaRequest (@NotNull Boolean activa) {
    
}
