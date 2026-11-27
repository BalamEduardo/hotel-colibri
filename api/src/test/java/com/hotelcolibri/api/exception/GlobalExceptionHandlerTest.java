package com.hotelcolibri.api.exception;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ControladorPrueba())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @ParameterizedTest
    @ValueSource(ints = {400, 404, 409, 422, 502, 503})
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
    }
}