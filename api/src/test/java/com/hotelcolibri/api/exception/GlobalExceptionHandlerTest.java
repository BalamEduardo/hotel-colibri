package com.hotelcolibri.api.exception;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ControladorPrueba())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @ParameterizedTest
    @ValueSource(ints = { 400, 404, 409, 422, 502, 503 })
    void comprobarExcepciones(int codigo) throws Exception {

        mockMvc.perform(get("/prueba/" + codigo))
                .andExpect(status().is(codigo))
                .andExpect(jsonPath("$.status").value(codigo))
                .andExpect(jsonPath("$.detail").value("Error de prueba"));
    }

    @RestController
    static class ControladorPrueba {

        @GetMapping("/prueba/{codigo}")
        public void provocarError(@PathVariable("codigo") int codigo) {

            switch (codigo) {
                case 400 -> throw new DatosInvalidosException("Error de prueba");
                case 404 -> throw new RecursoNoEncontradoException("Error de prueba");
                case 409 -> throw new ConflictoException("Error de prueba");
                case 422 -> throw new ReglaNegocioException("Error de prueba");
                case 502 -> throw new ServicioExternoException("Error de prueba");
                case 503 -> throw new ServicioNoDisponibleException("Error de prueba");
                default -> throw new IllegalArgumentException();
            }
        }

        @PostMapping("/prueba/datos")
        public void recibirDatos(@Valid @RequestBody DatosPrueba datos) {
        }

        @GetMapping("/prueba/parametro")
        public void recibirParametro(@RequestParam("moneda") String moneda) {
        }

        @GetMapping("/prueba/cantidad")
        public void recibirCantidad(@RequestParam("cantidad") @Min(1) int cantidad) {
        }

        record DatosPrueba(@NotBlank String nombre) {
        }
    }

    @Test
    void comprobarJsonInvalido() throws Exception {
        mockMvc.perform(post("/prueba/datos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void comprobarCampoVacio() throws Exception {
        mockMvc.perform(post("/prueba/datos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void comprobarTipoIncorrecto() throws Exception {
        mockMvc.perform(get("/prueba/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void comprobarParametroAusente() throws Exception {
        mockMvc.perform(get("/prueba/parametro"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void comprobarParametroInvalido() throws Exception {
        mockMvc.perform(get("/prueba/cantidad")
                .param("cantidad", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }
}