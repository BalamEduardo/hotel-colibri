package com.hotelcolibri.api.soap;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class PagosSoapAdapter implements PagosClient {

    private final SoapClientFactory factory;

    public PagosSoapAdapter(SoapClientFactory factory) {
        this.factory = factory;
    }

    @Override
    public String autorizarPago(String referencia, BigDecimal monto,
            String moneda, String tokenTarjeta) {

        return SoapExecutor.ejecutar(() -> factory.crearClientePagos()
                .autorizarPago(referencia, monto, moneda, tokenTarjeta));
    }

    @Override
    public String consultarPago(String folioPago) {
        return SoapExecutor.ejecutar(() -> factory.crearClientePagos()
                .consultarPago(folioPago));
    }

    @Override
    public boolean reembolsarPago(String folioPago) {
        return SoapExecutor.ejecutar(() -> factory.crearClientePagos()
                .reembolsarPago(folioPago));
    }

    @Override
    public String emitirFactura(String folioPago, String rfc, String razonSocial) {
        return SoapExecutor.ejecutar(() -> factory.crearClientePagos()
                .emitirFactura(folioPago, rfc, razonSocial));
    }
}