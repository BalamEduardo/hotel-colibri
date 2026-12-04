package com.hotelcolibri.api.soap;

import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.function.Supplier;

import com.hotelcolibri.api.exception.ConflictoException;
import com.hotelcolibri.api.exception.DatosInvalidosException;
import com.hotelcolibri.api.exception.RecursoNoEncontradoException;
import com.hotelcolibri.api.exception.ReglaNegocioException;
import com.hotelcolibri.api.exception.ServicioExternoException;
import com.hotelcolibri.api.exception.ServicioNoDisponibleException;

import jakarta.xml.ws.WebServiceException;
import jakarta.xml.ws.soap.SOAPFaultException;

public class SoapExecutor {

    private SoapExecutor() {

    }

    public static <T> T ejecutar(Supplier<T> operacion) {
        try {
            T resultado = operacion.get();

            if (resultado == null) {
                throw new ServicioExternoException("Respuesta vacía por parte del servicio SOAP");
            }

            return resultado;

        } catch (SOAPFaultException e) {
            throw traducirFault(e);

        } catch (WebServiceException e) {
            if (esErrorConexion(e)) {
                throw new ServicioNoDisponibleException(
                        "El servicio SOAP no está disponible");
            }

            throw new ServicioExternoException(
                    "Error de comunicación con el servicio SOAP");
        }
    }

    private static RuntimeException traducirFault(SOAPFaultException e) {

        var fault = e.getFault();
        var qName = (fault != null) ? fault.getFaultCodeAsQName() : null;
        String codigo = (qName != null) ? qName.getLocalPart() : null;

        if (codigo == null) {
            return new ServicioExternoException(
                    "Error inesperado del servicio SOAP");
        }

        return switch (codigo) {

            case "Client.MonedaNoSoportada" ->
                new DatosInvalidosException("Moneda no soportada");

            case "Client.MontoInvalido" ->
                new DatosInvalidosException("Monto inválido");

            case "Client.RfcInvalido" ->
                new DatosInvalidosException("RFC inválido");

            case "Client.PagoInexistente" ->
                new RecursoNoEncontradoException("Pago inexistente");

            case "Client.PagoDuplicado" ->
                new ConflictoException("Pago duplicado");

            case "Client.FacturaDuplicada" ->
                new ConflictoException("Factura duplicada");

            case "Client.PagoYaReembolsado" ->
                new ConflictoException("Pago ya reembolsado");

            case "Client.PagoNoFacturable" ->
                new ConflictoException("Pago no facturable");

            case "Client.PagoRechazado" ->
                new ReglaNegocioException("Pago rechazado");

            case "Client.TokenInvalido" ->
                new ReglaNegocioException("Token inválido");

            default ->
                new ServicioExternoException(
                    "Error inesperado del servicio SOAP");
        };
    }

    private static boolean esErrorConexion(Throwable error) {

        while (error != null) {

            if (error instanceof SocketException
                    || error instanceof SocketTimeoutException
                    || error instanceof UnknownHostException) {
                return true;
            }

            error = error.getCause();
        }

        return false;
    }
}
