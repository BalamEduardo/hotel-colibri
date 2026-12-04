package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.HuespedLd;
import com.hotelcolibri.api.dto.HuespedRequest;
import com.hotelcolibri.api.model.Huesped;
import com.hotelcolibri.api.service.HuespedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Huéspedes")
@RestController
@RequestMapping("/api/v1/huespedes")
public class HuespedController {

    private final HuespedService huespedService;

    public HuespedController(HuespedService huespedService) {
        this.huespedService = huespedService;
    }

    @Operation(summary = "Listar huéspedes")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<HuespedLd> listar() {
        return huespedService.listar().stream().map(HuespedLd::desde).toList();
    }

    @Operation(summary = "Consultar huésped por identificador")
    @ApiResponse(responseCode = "200", description = "Huésped encontrado")
    @ApiResponse(responseCode = "404", description = "Huésped no encontrado")
    @GetMapping("/{id}")
    public HuespedLd obtener(@PathVariable Long id) {
        return HuespedLd.desde(huespedService.obtener(id));
    }

    @Operation(summary = "Crear huésped")
    @ApiResponse(responseCode = "201", description = "Huésped creado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "Correo electrónico duplicado")
    @PostMapping
    public ResponseEntity<HuespedLd> crear(@Valid @RequestBody HuespedRequest huesped) {
        Huesped creado = huespedService.crear(huesped.aEntidad());
        URI ubicacion = URI.create("/api/v1/huespedes/" + creado.getId());
        return ResponseEntity.created(ubicacion).body(HuespedLd.desde(creado));
    }

    @Operation(summary = "Actualizar huésped")
    @ApiResponse(responseCode = "200", description = "Huésped actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Huésped no encontrado")
    @ApiResponse(responseCode = "409", description = "Correo electrónico duplicado")
    @PutMapping("/{id}")
    public HuespedLd actualizar(@PathVariable Long id,
                                @Valid @RequestBody HuespedRequest huesped) {
        return HuespedLd.desde(huespedService.actualizar(id, huesped.aEntidad()));
    }
}