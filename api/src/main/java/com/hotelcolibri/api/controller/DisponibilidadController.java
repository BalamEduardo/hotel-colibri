package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.HabitacionLd;
import com.hotelcolibri.api.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Habitaciones")
@RestController
@RequestMapping("/api/v1/habitaciones")
public class DisponibilidadController {

    private final ReservaService servicio;

    public DisponibilidadController(ReservaService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Consultar habitaciones disponibles por rango de fechas y número de huéspedes")
    @ApiResponse(responseCode = "200", description = "Habitaciones disponibles obtenidas correctamente")
    @ApiResponse(responseCode = "400", description = "Parámetros de fecha o capacidad inválidos")
    @GetMapping("/disponibles")
    public List<HabitacionLd> disponibles(
            @RequestParam("fechaEntrada") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
            @RequestParam("fechaSalida") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
            @RequestParam("numeroHuespedes") Integer cantidad) {
        return servicio.disponibles(entrada, salida, cantidad);
    }
}
