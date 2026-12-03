package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.exception.ConflictoException;
import com.hotelcolibri.api.exception.ReglaNegocioException;
import com.hotelcolibri.api.exception.RecursoNoEncontradoException;
import com.hotelcolibri.api.exception.DatosInvalidosException;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PagosSoapIT {

    private final SoapClientFactory factory = new SoapClientFactory(
            "http://localhost:8001/",
            "http://localhost:8002/",
            3000,
            5000);

    private final PagosClient cliente = new PagosSoapAdapter(factory);

    private String autorizarPagoPrueba() {
        return cliente.autorizarPago(
                UUID.randomUUID().toString(),
                new BigDecimal("300.00"),
                "USD",
                "tok_aprobada");
    }

    @Test
    void probarCicloPago() {
        String folio = autorizarPagoPrueba();

        assertTrue(folio.matches("PAG-[0-9]{6}"));
        assertEquals("APROBADO", cliente.consultarPago(folio));

        String factura = cliente.emitirFactura(
                folio, "XAXX010101000", "Publico General");

        assertTrue(factura.matches("FAC-[0-9]{6}"));

        assertTrue(cliente.reembolsarPago(folio));
        assertEquals("REEMBOLSADO", cliente.consultarPago(folio));
    }

    @Test
    void probarPagoRechazado() {
        assertThrows(ReglaNegocioException.class, () -> cliente.autorizarPago(
                UUID.randomUUID().toString(),
                new BigDecimal("300.00"),
                "USD",
                "tok_rechazada"));
    }

    @Test
    void probarPagoInexistente() {
        assertThrows(RecursoNoEncontradoException.class, () -> cliente.consultarPago("INEXISTENTE"));
    }

    @Test
    void probarPagoDuplicado() {
        String referencia = UUID.randomUUID().toString();

        cliente.autorizarPago(
                referencia, new BigDecimal("300.00"),
                "USD", "tok_aprobada");

        assertThrows(ConflictoException.class, () -> cliente.autorizarPago(
                referencia, new BigDecimal("300.00"),
                "USD", "tok_aprobada"));
    }

    @Test
    void probarRfcInvalido() {
        String folio = autorizarPagoPrueba();

        assertThrows(DatosInvalidosException.class, () -> cliente.emitirFactura(
                folio, "RFC-INVALIDO", "Publico General"));
    }

    @Test
    void probarTokenInvalido() {
        assertThrows(ReglaNegocioException.class, () -> cliente.autorizarPago(
                UUID.randomUUID().toString(),
                new BigDecimal("300.00"),
                "USD",
                "tok_invalido"));
    }

    @Test
    void probarFacturaDuplicada() {
        String folio = autorizarPagoPrueba();

        cliente.emitirFactura(
                folio, "XAXX010101000", "Publico General");

        assertThrows(ConflictoException.class, () -> cliente.emitirFactura(
                folio, "XAXX010101000", "Publico General"));
    }

    @Test
    void probarPagoYaReembolsado() {
        String folio = autorizarPagoPrueba();

        cliente.reembolsarPago(folio);

        assertThrows(ConflictoException.class, () -> cliente.reembolsarPago(folio));
    }

    @Test
    void probarPagoNoFacturable() {
        String folio = autorizarPagoPrueba();

        cliente.reembolsarPago(folio);

        assertThrows(ConflictoException.class, () -> cliente.emitirFactura(
                folio, "XAXX010101000", "Publico General"));
    }

}