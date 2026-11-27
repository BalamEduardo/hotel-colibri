package com.hotelcolibri.api.soap;

import java.math.BigDecimal;

public interface PagosClient {

    String autorizarPago(String referencia, BigDecimal monto, String moneda, String tokenTarjeta);

    String consultarPago(String folioPago);

    boolean reembolsarPago(String folioPago);

    String emitirFactura(String folioPago, String rfc, String razonSocial);
}
