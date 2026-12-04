package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.ActualizarHabitacionRequest;
import com.hotelcolibri.api.dto.CambiarActivaRequest;
import com.hotelcolibri.api.dto.CrearHabitacionRequest;
import com.hotelcolibri.api.dto.HabitacionLd;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.service.HabitacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Habitaciones")
@RestController
@RequestMapping("/api/v1/habitaciones")
public class HabitacionController {

    private final HabitacionService habitacionService;

    public HabitacionController(HabitacionService habitacionService) {
        this.habitacionService = habitacionService;
    }

    @Operation(summary = "Listar habitaciones")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<HabitacionLd> listar() {
        return habitacionService.listar().stream().map(HabitacionLd::desde).toList();
    }

    @Operation(summary = "Consultar habitación por identificador")
    @ApiResponse(responseCode = "200", description = "Habitación encontrada")
    @ApiResponse(responseCode = "404", description = "Habitación no encontrada")
    @GetMapping("/{id}")
    public HabitacionLd obtener(@PathVariable Long id) {
        return HabitacionLd.desde(habitacionService.obtener(id));
    }

    @Operation(summary = "Crear habitación")
    @ApiResponse(responseCode = "201", description = "Habitación creada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "Número de habitación duplicado")
    @PostMapping
    public ResponseEntity<HabitacionLd> crear(@Valid @RequestBody CrearHabitacionRequest habitacion) {
        Habitacion creada = habitacionService.crear(habitacion.aEntidad());
        URI ubicacion = URI.create("/api/v1/habitaciones/" + creada.getId());
        return ResponseEntity.created(ubicacion).body(HabitacionLd.desde(creada));
    }

    @Operation(summary = "Actualizar habitación")
    @ApiResponse(responseCode = "200", description = "Habitación actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Habitación no encontrada")
    @ApiResponse(responseCode = "409", description = "Número de habitación duplicado")
    @PutMapping("/{id}")
    public HabitacionLd actualizar(@PathVariable Long id,
                                   @Valid @RequestBody ActualizarHabitacionRequest habitacion) {
        return HabitacionLd.desde(habitacionService.actualizar(id, habitacion.aEntidad()));
    }

    @Operation(summary = "Activar o desactivar habitación")
    @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Habitación no encontrada")
    @PatchMapping("/{id}")
    public HabitacionLd cambiarActiva(@PathVariable Long id,
                                      @Valid @RequestBody CambiarActivaRequest cuerpo) {
        return HabitacionLd.desde(habitacionService.cambiarActiva(id, cuerpo.activa()));
    }
}
