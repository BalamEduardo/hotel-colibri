package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.soap.generated.divisas.Divisas;
import com.hotelcolibri.api.soap.generated.divisas.DivisasService;
import com.hotelcolibri.api.soap.generated.pagos.Pagos;
import com.hotelcolibri.api.soap.generated.pagos.PagosService;

import jakarta.xml.ws.BindingProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SoapClientFactory {

    private final String divisasUrl;
    private final String pagosUrl;
    private final int connectTimeout;
    private final int requestTimeout;

    public SoapClientFactory(
            @Value("${soap.divisas.url}") String divisasUrl,
            @Value("${soap.pagos.url}") String pagosUrl,
            @Value("${soap.connect-timeout}") int connectTimeout,
            @Value("${soap.request-timeout}") int requestTimeout) {

        this.divisasUrl = divisasUrl;
        this.pagosUrl = pagosUrl;
        this.connectTimeout = connectTimeout;
        this.requestTimeout = requestTimeout;
    }

    public Divisas crearClienteDivisas() {
        DivisasService servicio = new DivisasService();
        Divisas cliente = servicio.getDivisas();

        configurarCliente((BindingProvider) cliente, divisasUrl);

        return cliente;
    }

    public Pagos crearClientePagos() {
        PagosService servicio = new PagosService();
        Pagos cliente = servicio.getPagos();

        configurarCliente((BindingProvider) cliente, pagosUrl);

        return cliente;
    }

    private void configurarCliente(
            BindingProvider cliente, String url) {

        cliente.getRequestContext().put(
                BindingProvider.ENDPOINT_ADDRESS_PROPERTY, url);

        cliente.getRequestContext().put(
                "com.sun.xml.ws.connect.timeout", connectTimeout);

        cliente.getRequestContext().put(
                "com.sun.xml.ws.request.timeout", requestTimeout);
    }
}