package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.dto.*;
import com.hotelcolibri.api.model.EstadoReserva;
import com.hotelcolibri.api.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Reservas")
@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService servicio;

    public ReservaController(ReservaService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Crear reserva pendiente y calcular su total en MXN")
    @ApiResponse(responseCode = "201", description = "Reserva creada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos o fechas inválidos")
    @ApiResponse(responseCode = "404", description = "Habitación o huésped no encontrados")
    @ApiResponse(responseCode = "409", description = "Habitación ocupada en esas fechas")
    @ApiResponse(responseCode = "422", description = "Capacidad excedida o habitación inactiva")
    @PostMapping
    public ResponseEntity<ReservaLd> crear(@Valid @RequestBody CrearReservaRequest datos) {
        ReservaLd reserva = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/v1/reservas/" + reserva.id())).body(reserva);
    }

    @Operation(summary = "Listar reservas con filtros opcionales por estado y huésped")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public List<ReservaLd> listar(@RequestParam(name = "estado", required = false) EstadoReserva estado,
                                  @RequestParam(name = "huespedId", required = false) Long huespedId) {
        return servicio.listar(estado, huespedId);
    }

    @Operation(summary = "Consultar reserva por identificador")
    @ApiResponse(responseCode = "200", description = "Reserva encontrada")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    @GetMapping("/{id}")
    public ReservaLd obtener(@PathVariable("id") Long id) {
        return servicio.obtener(id);
    }

    @Operation(summary = "Cotizar reserva en la moneda solicitada")
    @ApiResponse(responseCode = "200", description = "Cotización calculada correctamente")
    @ApiResponse(responseCode = "400", description = "Moneda inválida o no soportada")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    @ApiResponse(responseCode = "502", description = "Error inesperado del servicio SOAP de divisas")
    @ApiResponse(responseCode = "503", description = "Servicio SOAP de divisas no disponible")
    @GetMapping("/{id}/cotizacion")
    public CotizacionLd cotizar(@PathVariable("id") Long id, @RequestParam("moneda") String moneda) {
        return servicio.cotizar(id, moneda);
    }

    @Operation(summary = "Autorizar pago y confirmar reserva")
    @ApiResponse(responseCode = "200", description = "Pago aprobado y reserva confirmada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o moneda no soportada")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    @ApiResponse(responseCode = "409", description = "Estado inválido o pago duplicado")
    @ApiResponse(responseCode = "422", description = "Token inválido o pago rechazado")
    @ApiResponse(responseCode = "502", description = "Error inesperado de un servicio SOAP")
    @ApiResponse(responseCode = "503", description = "Servicio SOAP no disponible")
    @PostMapping("/{id}/pago")
    public ReservaLd pagar(@PathVariable("id") Long id, @Valid @RequestBody PagarReservaRequest datos) {
        return servicio.pagar(id, datos);
    }

    @Operation(summary = "Emitir factura para una reserva pagada")
    @ApiResponse(responseCode = "200", description = "Factura emitida correctamente")
    @ApiResponse(responseCode = "400", description = "Datos o RFC inválidos")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    @ApiResponse(responseCode = "409", description = "Reserva no facturable o factura duplicada")
    @ApiResponse(responseCode = "502", description = "Error inesperado del servicio SOAP de pagos")
    @ApiResponse(responseCode = "503", description = "Servicio SOAP de pagos no disponible")
    @PostMapping("/{id}/factura")
    public ReservaLd facturar(@PathVariable("id") Long id, @Valid @RequestBody FacturarReservaRequest datos) {
        return servicio.facturar(id, datos);
    }

    @Operation(summary = "Cancelar, registrar llegada o registrar salida de una reserva")
    @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    @ApiResponse(responseCode = "409", description = "Transición de estado inválida")
    @ApiResponse(responseCode = "502", description = "Error inesperado del servicio SOAP de pagos")
    @ApiResponse(responseCode = "503", description = "Servicio SOAP de pagos no disponible")
    @PatchMapping("/{id}/estado")
    public ReservaLd cambiarEstado(@PathVariable("id") Long id,
                                   @Valid @RequestBody CambiarEstadoReservaRequest datos) {
        return servicio.cambiarEstado(id, datos.estado());
    }
}
