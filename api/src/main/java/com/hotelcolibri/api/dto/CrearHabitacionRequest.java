package com.hotelcolibri.api.dto;

import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.model.TipoHabitacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Datos de entrada para crear una habitación; si se omite activa, inicia en true. */
public class CrearHabitacionRequest {

    @NotBlank(message = "El número es obligatorio")
    private String numero;

    @NotNull(message = "El tipo es obligatorio")
    private TipoHabitacion tipo;

    @NotNull(message = "La capacidad es obligatoria")
    @Positive(message = "La capacidad debe ser mayor que cero")
    private Integer capacidad;

    @NotNull(message = "El precio por noche es obligatorio")
    @Positive(message = "El precio por noche debe ser mayor que cero")
    private BigDecimal precioPorNoche;

    @NotNull(message = "El estado activa es obligatorio")
    private Boolean activa = true;

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public TipoHabitacion getTipo() {
        return tipo;
    }

    public void setTipo(TipoHabitacion tipo) {
        this.tipo = tipo;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public BigDecimal getPrecioPorNoche() {
        return precioPorNoche;
    }

    public void setPrecioPorNoche(BigDecimal precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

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
