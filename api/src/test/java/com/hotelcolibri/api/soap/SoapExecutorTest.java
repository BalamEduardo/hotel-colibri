package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.exception.ServicioExternoException;

import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.ws.WebServiceException;
import jakarta.xml.ws.soap.SOAPFaultException;

import javax.xml.namespace.QName;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class SoapExecutorTest {

    @Test
    void probarFaultDesconocido() throws Exception {

        SOAPFault fault = SOAPFactory.newInstance().createFault(
            "Error inesperado",
            new QName(
                "http://schemas.xmlsoap.org/soap/envelope/",
                "Server"
            )
        );

        assertThrows(ServicioExternoException.class, () ->
            SoapExecutor.ejecutar(() -> {
                throw new SOAPFaultException(fault);
            })
        );
    }

    @Test
    void probarFaultIncompleto() {
        SOAPFault faultSinCodigo = mock(SOAPFault.class);

        assertThrows(ServicioExternoException.class, () ->
            SoapExecutor.ejecutar(() -> {
                throw new SOAPFaultException(faultSinCodigo);
            })
        );
    }

    @Test
    void probarRespuestaVacia() {

        assertThrows(ServicioExternoException.class, () ->
            SoapExecutor.ejecutar(() -> null)
        );
    }

    @Test
    void probarErrorComunicacionInesperado() {

        assertThrows(ServicioExternoException.class, () ->
            SoapExecutor.ejecutar(() -> {
                throw new WebServiceException("Error inesperado");
            })
        );
    }
}