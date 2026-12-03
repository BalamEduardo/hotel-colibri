package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.exception.ServicioNoDisponibleException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicioNoDisponibleIT {

    private final SoapClientFactory factory =
        new SoapClientFactory(
            "http://localhost:19991/",
            "http://localhost:19992/",
            3000,
            5000
        );

    private final DivisasClient divisas =
        new DivisasSoapAdapter(factory);

    private final PagosClient pagos =
        new PagosSoapAdapter(factory);

    @Test
    void probarDivisasNoDisponible() {
        assertThrows(
            ServicioNoDisponibleException.class,
            () -> divisas.listarMonedas()
        );
    }

    @Test
    void probarPagosNoDisponible() {
        assertThrows(
            ServicioNoDisponibleException.class,
            () -> pagos.consultarPago("PAG-000001")
        );
    }
}