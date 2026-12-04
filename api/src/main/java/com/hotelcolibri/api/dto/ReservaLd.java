package com.hotelcolibri.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hotelcolibri.api.model.Reserva;
import com.hotelcolibri.api.model.EstadoReserva;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaLd(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        Long id,
        String reservationId,
        String reservationStatus,
        LocalDate checkinTime,
        LocalDate checkoutTime,
        HuespedLd underName,
        HabitacionLd reservationFor,
        BigDecimal totalPrice,
        String priceCurrency,
        Integer numAdults,
        EstadoReserva estadoHotel,
        BigDecimal totalMxn,
        String folioPago,
        String monedaPago,
        BigDecimal montoPagado,
        String folioFactura) {
    public static ReservaLd desde(Reserva r) {
        String estadoSchema = switch (r.getEstado()) {
            case PENDIENTE -> "ReservationPending";
            case CANCELADA -> "ReservationCancelled";
            case CONFIRMADA, EN_CURSO, FINALIZADA -> "ReservationConfirmed";
        };
        return new ReservaLd("https://schema.org", "LodgingReservation", r.getId(),
                "RES-" + r.getId(), "https://schema.org/" + estadoSchema,
                r.getFechaEntrada(), r.getFechaSalida(), HuespedLd.desde(r.getHuesped()),
                HabitacionLd.desde(r.getHabitacion()), r.getTotalMxn(), "MXN",
                r.getNumeroHuespedes(), r.getEstado(), r.getTotalMxn(),
                r.getFolio_pago(), r.getMoneda_pago(), r.getMontoPagado(), r.getFolioFactura());
    }
}
