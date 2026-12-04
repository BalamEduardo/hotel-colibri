package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.CambiarActivaRequest;
import com.hotelcolibri.api.dto.ActualizarHabitacionRequest;
import com.hotelcolibri.api.dto.HabitacionLd;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.service.HabitacionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/habitaciones")
public class HabitacionController {

    private final HabitacionService habitacionService;

    public HabitacionController(HabitacionService habitacionService) {
        this.habitacionService = habitacionService;
    }

    @GetMapping
    public List<HabitacionLd> listar() {
        return habitacionService.listar().stream().map(HabitacionLd::desde).toList();
    }

    @GetMapping("/{id}")
    public HabitacionLd obtener(@PathVariable Long id) {
        return HabitacionLd.desde(habitacionService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<HabitacionLd> crear(@Valid @RequestBody Habitacion habitacion) {
        Habitacion creada = habitacionService.crear(habitacion);
        URI ubicacion = URI.create("/api/v1/habitaciones/" + creada.getId());
        return ResponseEntity.created(ubicacion).body(HabitacionLd.desde(creada));
    }

    @PutMapping("/{id}")
    public HabitacionLd actualizar(@PathVariable Long id,
                                   @Valid @RequestBody ActualizarHabitacionRequest habitacion) {
        return HabitacionLd.desde(habitacionService.actualizar(id, habitacion.aEntidad()));
    }

    @PatchMapping("/{id}")
    public HabitacionLd cambiarActiva(@PathVariable Long id,
                                    @Valid @RequestBody CambiarActivaRequest cuerpo) {
        return HabitacionLd.desde(habitacionService.cambiarActiva(id, cuerpo.activa()));
    }
}
