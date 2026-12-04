package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.exception.GlobalExceptionHandler;
import com.hotelcolibri.api.exception.ServicioExternoException;
import com.hotelcolibri.api.exception.ServicioNoDisponibleException;
import com.hotelcolibri.api.soap.DivisasClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DivisasControllerTest {

    private MockMvc crearMockMvc(Supplier<List<String>> respuestaListarMonedas) {
        DivisasClient clienteSimulado = new DivisasClient() {
            @Override
            public List<String> listarMonedas() {
                return respuestaListarMonedas.get();
            }

            @Override
            public BigDecimal obtenerTipoCambio(String origen, String destino) {
                throw new UnsupportedOperationException();
            }

            @Override
            public BigDecimal convertir(BigDecimal monto, String origen, String destino) {
                throw new UnsupportedOperationException();
            }
        };

        return MockMvcBuilders
                .standaloneSetup(new DivisasController(clienteSimulado))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listarMonedasDevuelveOk() throws Exception {
        MockMvc mockMvc = crearMockMvc(() -> List.of("MXN", "USD", "EUR", "CAD"));

        mockMvc.perform(get("/api/v1/divisas"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0]").value("MXN"))
                .andExpect(jsonPath("$[1]").value("USD"))
                .andExpect(jsonPath("$[2]").value("EUR"))
                .andExpect(jsonPath("$[3]").value("CAD"));
    }

    @Test
    void listarMonedasDevuelve502AnteErrorExterno() throws Exception {
        MockMvc mockMvc = crearMockMvc(() -> {
            throw new ServicioExternoException("Error inesperado del servicio SOAP");
        });

        mockMvc.perform(get("/api/v1/divisas"))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.detail").value("Error inesperado del servicio SOAP"));
    }

    @Test
    void listarMonedasDevuelve503CuandoServicioNoDisponible() throws Exception {
        MockMvc mockMvc = crearMockMvc(() -> {
            throw new ServicioNoDisponibleException("El servicio SOAP no está disponible");
        });

        mockMvc.perform(get("/api/v1/divisas"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.detail").value("El servicio SOAP no está disponible"));
    }
}
