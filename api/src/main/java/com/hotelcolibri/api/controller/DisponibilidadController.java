package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.HabitacionLd;
import com.hotelcolibri.api.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/habitaciones")
public class DisponibilidadController {
    private final ReservaService servicio;
    public DisponibilidadController(ReservaService servicio) { this.servicio = servicio; }

    @Operation(summary = "Consultar habitaciones activas sin traslape y con capacidad suficiente")
    @GetMapping("/disponibles")
    public List<HabitacionLd> disponibles(
            @RequestParam("fechaEntrada") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
            @RequestParam("fechaSalida") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
            @RequestParam("numeroHuespedes") Integer cantidad) {
        return servicio.disponibles(entrada, salida, cantidad);
    }
}
