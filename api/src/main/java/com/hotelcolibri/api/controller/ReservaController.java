package com.hotelcolibri.api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotelcolibri.api.dto.CambiarEstadoReservaRequest;
import com.hotelcolibri.api.dto.CotizacionResponse;
import com.hotelcolibri.api.dto.CrearReservaRequest;
import com.hotelcolibri.api.dto.FacturarReservaRequest;
import com.hotelcolibri.api.dto.PagarReservaRequest;
import com.hotelcolibri.api.model.Reserva;
import com.hotelcolibri.api.service.ReservaService;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public List<Reserva> listar() {
        return reservaService.listar();
    }

    @GetMapping("/{id}")
    public Reserva obtener(@PathVariable Long id) {
        return reservaService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Reserva> crear(@RequestBody CrearReservaRequest request) {
        Reserva creada = reservaService.crear(request);
        URI ubicacion = URI.create("/api/v1/reservas/" + creada.getId());
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @GetMapping("/{id}/cotizacion")
    public CotizacionResponse cotizar(
            @PathVariable Long id,
            @RequestParam String moneda) {
        return reservaService.cotizar(id, moneda);
    }

    @PostMapping("/{id}/pago")
    public Reserva pagar(
            @PathVariable Long id,
            @RequestBody PagarReservaRequest request) {
        return reservaService.pagar(id, request);
    }

    @PostMapping("/{id}/factura")
    public Reserva facturar(
            @PathVariable Long id,
            @RequestBody FacturarReservaRequest request) {
        return reservaService.facturar(id, request);
    }

    @PatchMapping("/{id}/estado")
    public Reserva cambiarEstado(
            @PathVariable Long id,
            @RequestBody CambiarEstadoReservaRequest request) {
        return reservaService.cambiarEstado(id, request);
    }
}
