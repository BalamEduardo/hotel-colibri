package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.exception.DatosInvalidosException;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DivisasSoapIT {

    private final SoapClientFactory factory =
        new SoapClientFactory(
            "http://localhost:8001/",
            "http://localhost:8002/",
            3000,
            5000
        );

    private final DivisasClient cliente =
        new DivisasSoapAdapter(factory);

    @Test
    void probarListadoMonedas() {
        List<String> monedas = cliente.listarMonedas();

        assertEquals(List.of("MXN", "USD", "EUR", "CAD"), monedas);
    }

    @Test
    void probarTipoCambio() {
        BigDecimal resultado =
            cliente.obtenerTipoCambio("USD", "EUR");

        assertEquals(new BigDecimal("0.857143"), resultado);
    }

    @Test
    void probarConversion() {
        BigDecimal resultado = cliente.convertir(
            new BigDecimal("5400"), "MXN", "USD"
        );

        assertEquals(new BigDecimal("300.00"), resultado);
    }

    @Test
    void probarMonedaNoSoportada() {
        assertThrows(DatosInvalidosException.class, () ->
            cliente.convertir(
                new BigDecimal("5400"), "MXN", "JPY"
            )
        );
    }

    @Test
    void probarMontoInvalido() {
        assertThrows(DatosInvalidosException.class, () ->
            cliente.convertir(
                new BigDecimal("-100"), "MXN", "USD"
            )
        );
    }
}