package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.soap.DivisasClient;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Divisas")
@RestController
@RequestMapping("/api/v1/divisas")
public class DivisasController {

    private final DivisasClient divisasClient;

    public DivisasController(DivisasClient divisasClient) {
        this.divisasClient = divisasClient;
    }

    @Operation(summary = "Listar monedas disponibles")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @ApiResponse(responseCode = "502", description = "Error inesperado del servicio SOAP")
    @ApiResponse(responseCode = "503", description = "Servicio SOAP no disponible")
    @GetMapping
    public List<String> listarMonedas() {
        return divisasClient.listarMonedas();
    }
}