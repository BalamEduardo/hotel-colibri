package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.exception.ServicioExternoException;
import com.hotelcolibri.api.soap.generated.divisas.Divisas;
import jakarta.xml.ws.Holder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DivisasSoapAdapterTest {

    private DivisasSoapAdapter crearAdaptadorConRespuesta(BigDecimal montoDevuelto, String monedaDevuelta) {
        SoapClientFactory factory = mock(SoapClientFactory.class);
        Divisas clienteSoap = mock(Divisas.class);
        when(factory.crearClienteDivisas()).thenReturn(clienteSoap);

        doAnswer(invocation -> {
            Holder<BigDecimal> resultado = invocation.getArgument(3);
            Holder<String> monedaDestino = invocation.getArgument(4);
            resultado.value = montoDevuelto;
            monedaDestino.value = monedaDevuelta;
            return null;
        }).when(clienteSoap).convertir(any(), any(), any(), any(), any());

        return new DivisasSoapAdapter(factory);
    }

    @Test
    void convertirConMontoYMonedaCoincidente() {
        DivisasSoapAdapter adapter = crearAdaptadorConRespuesta(new BigDecimal("300.00"), "USD");

        BigDecimal resultado = adapter.convertir(new BigDecimal("5400"), "MXN", "usd");

        assertEquals(new BigDecimal("300.00"), resultado);
    }

    @Test
    void convertirCompatibleCuandoProveedorOmiteMonedaDestino() {
        DivisasSoapAdapter adapter = crearAdaptadorConRespuesta(new BigDecimal("300.00"), null);

        BigDecimal resultado = adapter.convertir(new BigDecimal("5400"), "MXN", "USD");

        assertEquals(new BigDecimal("300.00"), resultado);
    }

    @Test
    void convertirFallaCon502CuandoMonedaNoCoincide() {
        DivisasSoapAdapter adapter = crearAdaptadorConRespuesta(new BigDecimal("300.00"), "EUR");

        assertThrows(ServicioExternoException.class,
                () -> adapter.convertir(new BigDecimal("5400"), "MXN", "USD"));
    }

    @Test
    void convertirFallaCon502CuandoMonedaEstaEnBlanco() {
        DivisasSoapAdapter adapter = crearAdaptadorConRespuesta(new BigDecimal("300.00"), "   ");

        assertThrows(ServicioExternoException.class,
                () -> adapter.convertir(new BigDecimal("5400"), "MXN", "USD"));
    }

    @Test
    void convertirFallaCon502CuandoMontoEsCeroONegativo() {
        DivisasSoapAdapter adapterCero = crearAdaptadorConRespuesta(BigDecimal.ZERO, "USD");
        DivisasSoapAdapter adapterNegativo = crearAdaptadorConRespuesta(new BigDecimal("-10.00"), "USD");

        assertThrows(ServicioExternoException.class,
                () -> adapterCero.convertir(new BigDecimal("5400"), "MXN", "USD"));
        assertThrows(ServicioExternoException.class,
                () -> adapterNegativo.convertir(new BigDecimal("5400"), "MXN", "USD"));
    }

    @Test
    void convertirFallaCon502CuandoMontoEsNulo() {
        DivisasSoapAdapter adapter = crearAdaptadorConRespuesta(null, "USD");

        assertThrows(ServicioExternoException.class,
                () -> adapter.convertir(new BigDecimal("5400"), "MXN", "USD"));
    }
}
