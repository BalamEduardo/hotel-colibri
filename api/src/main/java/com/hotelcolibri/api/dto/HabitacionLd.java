package com.hotelcolibri.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.model.TipoHabitacion;

import java.math.BigDecimal;

public record HabitacionLd(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        Long id,
        String numero,
        TipoHabitacion tipo,
        Integer capacidad,
        BigDecimal precioPorNoche,
        Boolean activa,
        String identifier,
        String name,
        Occupancy occupancy,
        Offer offers) {

    public record Occupancy(
            @JsonProperty("@type") String type,
            Integer maxValue) {
    }

    public record Offer(
            @JsonProperty("@type") String type,
            BigDecimal price,
            String priceCurrency,
            String availability) {
    }

    public static HabitacionLd desde(Habitacion h) {
        String disponibilidad = Boolean.TRUE.equals(h.getActiva())
                ? "https://schema.org/InStock"
                : "https://schema.org/OutOfStock";
        return new HabitacionLd(
                "https://schema.org",
                "HotelRoom",
                h.getId(),
                h.getNumero(),
                h.getTipo(),
                h.getCapacidad(),
                h.getPrecioPorNoche(),
                h.getActiva(),
                h.getNumero(),
                "Habitación " + h.getNumero() + " · " + h.getTipo(),
                new Occupancy("QuantitativeValue", h.getCapacidad()),
                new Offer("Offer", h.getPrecioPorNoche(), "MXN", disponibilidad));
    }
}
