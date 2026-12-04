package com.hotelcolibri.api.controller;

import com.hotelcolibri.api.exception.GlobalExceptionHandler;
import com.hotelcolibri.api.model.Huesped;
import com.hotelcolibri.api.service.HuespedService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HuespedControllerTest {

    private MockMvc crearMockMvc() {
        HuespedService servicio = mock(HuespedService.class);
        when(servicio.crear(any(Huesped.class))).thenAnswer(inv -> inv.getArgument(0));

        return MockMvcBuilders
                .standaloneSetup(new HuespedController(servicio))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void crearHuespedValidoDevuelve201() throws Exception {
        MockMvc mockMvc = crearMockMvc();

        mockMvc.perform(post("/api/v1/huespedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Ana Torres",
                                  "correo": "ana@example.com",
                                  "telefono": "2291234567"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ana Torres"))
                .andExpect(jsonPath("$.email").value("ana@example.com"));
    }

    @Test
    void crearHuespedConCorreoInvalidoDevuelve400ConMensajeEspecifico() throws Exception {
        MockMvc mockMvc = crearMockMvc();

        mockMvc.perform(post("/api/v1/huespedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Ana Torres",
                                  "correo": "correo-invalido",
                                  "telefono": "2291234567"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("El correo no tiene un formato válido"));
    }
}
