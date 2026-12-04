package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.model.Huesped;
import com.hotelcolibri.api.service.HuespedService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/huespedes")
public class HuespedController {

    private final HuespedService huespedService;

    public HuespedController(HuespedService huespedService) {
        this.huespedService = huespedService;
    }

    @GetMapping
    public List<Huesped> listar() {
        return huespedService.listar();
    }

    @GetMapping("/{id}")
    public Huesped obtener(@PathVariable Long id) {
        return huespedService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Huesped> crear(@Valid @RequestBody Huesped huesped) {
        Huesped creado = huespedService.crear(huesped);
        URI ubicacion = URI.create("/api/v1/huespedes/" + creado.getId());
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    public Huesped actualizar(@PathVariable Long id,
                              @Valid @RequestBody Huesped huesped) {
        return huespedService.actualizar(id, huesped);
    }
}
