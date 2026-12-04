package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.CambiarActivaRequest;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.service.HabitacionService;
import com.hotelcolibri.api.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/habitaciones")
public class HabitacionController {

    private final HabitacionService habitacionService;
    private final ReservaService reservaService;

    public HabitacionController(HabitacionService habitacionService,
                                ReservaService reservaService) {
        this.habitacionService = habitacionService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public List<Habitacion> listar() {
        return habitacionService.listar();
    }

    @GetMapping("/disponibles")
    public List<Habitacion> listarDisponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEntrada,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaSalida) {
        return reservaService.listarDisponibles(fechaEntrada, fechaSalida);
    }

    @GetMapping("/{id}")
    public Habitacion obtener(@PathVariable Long id) {
        return habitacionService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Habitacion> crear(@Valid @RequestBody Habitacion habitacion) {
        Habitacion creada = habitacionService.crear(habitacion);
        URI ubicacion = URI.create("/api/v1/habitaciones/" + creada.getId());
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    public Habitacion actualizar(@PathVariable Long id,
                                 @Valid @RequestBody Habitacion habitacion) {
        return habitacionService.actualizar(id, habitacion);
    }

    @PatchMapping("/{id}")
    public Habitacion cambiarActiva(@PathVariable Long id,
                                    @Valid @RequestBody CambiarActivaRequest cuerpo) {
        return habitacionService.cambiarActiva(id, cuerpo.getActiva());
    }
}