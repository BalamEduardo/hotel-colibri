package com.hotelcolibri.api.dto;

import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.model.TipoHabitacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/** Datos completos para PUT: activa se debe indicar expresamente. */
public record ActualizarHabitacionRequest(
        @NotBlank(message = "El numero es obligatorio") String numero,
        @NotNull(message = "El tipo es obligatorio") TipoHabitacion tipo,
        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor que cero") Integer capacidad,
        @NotNull(message = "El precio por noche es obligatorio")
        @Positive(message = "El precio por noche debe ser mayor que cero") BigDecimal precioPorNoche,
        @NotNull(message = "El estado activa es obligatorio") Boolean activa) {

    public Habitacion aEntidad() {
        Habitacion habitacion = new Habitacion();
        habitacion.setNumero(numero);
        habitacion.setTipo(tipo);
        habitacion.setCapacidad(capacidad);
        habitacion.setPrecioPorNoche(precioPorNoche);
        habitacion.setActiva(activa);
        return habitacion;
    }
}
