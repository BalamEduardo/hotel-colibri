package com.hotelcolibri.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hotelcolibri.api.model.Huesped;

public record HuespedLd(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        String identifier,
        String name,
        String email,
        String telephone) {

    public static HuespedLd desde(Huesped h) {
        return new HuespedLd(
                "https://schema.org",
                "Person",
                String.valueOf(h.getId()),
                h.getNombre(),
                h.getCorreo(),
                h.getTelefono());
    }
}