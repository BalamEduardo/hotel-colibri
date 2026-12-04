package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.*;
import com.hotelcolibri.api.model.EstadoReserva;
import com.hotelcolibri.api.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {
    private final ReservaService servicio;

    public ReservaController(ReservaService servicio) { this.servicio = servicio; }

    @Operation(summary = "Crear reserva pendiente y calcular su total en MXN")
    @PostMapping
    public ResponseEntity<ReservaLd> crear(@Valid @RequestBody CrearReservaRequest datos) {
        ReservaLd reserva = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/v1/reservas/" + reserva.id())).body(reserva);
    }

    @Operation(summary = "Listar reservas; filtros opcionales por estado y huésped")
    @GetMapping
    public List<ReservaLd> listar(@RequestParam(name="estado", required=false) EstadoReserva estado,
                                 @RequestParam(name="huespedId", required=false) Long huespedId) {
        return servicio.listar(estado, huespedId);
    }

    @Operation(summary = "Consultar una reserva")
    @GetMapping("/{id}")
    public ReservaLd obtener(@PathVariable("id") Long id) { return servicio.obtener(id); }

    @Operation(summary = "Cotizar una reserva en la moneda solicitada")
    @GetMapping("/{id}/cotizacion")
    public CotizacionLd cotizar(@PathVariable("id") Long id, @RequestParam("moneda") String moneda) {
        return servicio.cotizar(id, moneda);
    }

    @Operation(summary = "Autorizar pago y confirmar la reserva")
    @PostMapping("/{id}/pago")
    public ReservaLd pagar(@PathVariable("id") Long id, @Valid @RequestBody PagarReservaRequest datos) {
        return servicio.pagar(id, datos);
    }

    @Operation(summary = "Emitir una factura para una reserva pagada")
    @PostMapping("/{id}/factura")
    public ReservaLd facturar(@PathVariable("id") Long id, @Valid @RequestBody FacturarReservaRequest datos) {
        return servicio.facturar(id, datos);
    }

    @Operation(summary = "Cancelar, registrar llegada o registrar salida")
    @PatchMapping("/{id}/estado")
    public ReservaLd cambiarEstado(@PathVariable("id") Long id, @Valid @RequestBody CambiarEstadoReservaRequest datos) {
        return servicio.cambiarEstado(id, datos.estado());
    }
}
