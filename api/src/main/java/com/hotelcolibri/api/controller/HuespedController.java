package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.HuespedLd;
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
    public List<HuespedLd> listar() {
        return huespedService.listar().stream().map(HuespedLd::desde).toList();
    }

    @GetMapping("/{id}")
    public HuespedLd obtener(@PathVariable Long id) {
        return HuespedLd.desde(huespedService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<HuespedLd> crear(@Valid @RequestBody Huesped huesped) {
        Huesped creado = huespedService.crear(huesped);
        URI ubicacion = URI.create("/api/v1/huespedes/" + creado.getId());
        return ResponseEntity.created(ubicacion).body(HuespedLd.desde(creado));
    }

    @PutMapping("/{id}")
    public HuespedLd actualizar(@PathVariable Long id,
                                @Valid @RequestBody Huesped huesped) {
        return HuespedLd.desde(huespedService.actualizar(id, huesped));
    }
}