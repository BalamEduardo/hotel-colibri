package com.hotelcolibri.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record CotizacionLd(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        String reservationId,
        BigDecimal price,
        String priceCurrency,
        BigDecimal totalMxn) {
    public static CotizacionLd desde(Long id, BigDecimal monto, String moneda, BigDecimal totalMxn) {
        return new CotizacionLd("https://schema.org", "PriceSpecification",
                "RES-" + id, monto, moneda, totalMxn);
    }
}
