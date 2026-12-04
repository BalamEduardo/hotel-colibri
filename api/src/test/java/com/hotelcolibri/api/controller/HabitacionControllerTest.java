package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.exception.GlobalExceptionHandler;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.service.HabitacionService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HabitacionControllerTest {

    private MockMvc crearMockMvc() {
        HabitacionService servicio = mock(HabitacionService.class);
        when(servicio.crear(any(Habitacion.class))).thenAnswer(inv -> inv.getArgument(0));

        return MockMvcBuilders
                .standaloneSetup(new HabitacionController(servicio))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void crearSinActivaUsaTruePorDefecto() throws Exception {
        MockMvc mockMvc = crearMockMvc();

        mockMvc.perform(post("/api/v1/habitaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numero": "301",
                                  "tipo": "DOBLE",
                                  "capacidad": 2,
                                  "precioPorNoche": 1900.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value("301"))
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    void crearConActivaNuloDevuelve400ConMensajeEspecifico() throws Exception {
        MockMvc mockMvc = crearMockMvc();

        mockMvc.perform(post("/api/v1/habitaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numero": "302",
                                  "tipo": "DOBLE",
                                  "capacidad": 2,
                                  "precioPorNoche": 1900.00,
                                  "activa": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("El estado activa es obligatorio"));
    }

    @Test
    void crearConActivaFalseConservaElValor() throws Exception {
        MockMvc mockMvc = crearMockMvc();

        mockMvc.perform(post("/api/v1/habitaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numero": "303",
                                  "tipo": "SUITE",
                                  "capacidad": 4,
                                  "precioPorNoche": 3500.00,
                                  "activa": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activa").value(false));
    }
}
