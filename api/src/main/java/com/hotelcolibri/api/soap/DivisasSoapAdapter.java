package com.hotelcolibri.api.soap;

import java.math.BigDecimal;
import java.util.List;

import jakarta.xml.ws.Holder;
import org.springframework.stereotype.Component;

@Component
public class DivisasSoapAdapter implements DivisasClient {

    private final SoapClientFactory factory;

    public DivisasSoapAdapter(SoapClientFactory factory) {
        this.factory = factory;
    }

    @Override
    public List<String> listarMonedas() {
        return SoapExecutor.ejecutar(() -> factory.crearClienteDivisas()
                .listarMonedas()).getString();
    }

    @Override
    public BigDecimal obtenerTipoCambio(String origen, String destino) {
        return SoapExecutor.ejecutar(() -> factory.crearClienteDivisas()
                .obtenerTipoCambio(origen, destino));
    }

    @Override
    public BigDecimal convertir(BigDecimal monto, String origen, String destino) {
        return SoapExecutor.ejecutar(() -> {
            Holder<BigDecimal> resultado = new Holder<>();
            Holder<String> monedaDestino = new Holder<>();

            factory.crearClienteDivisas()
                    .convertir(monto, origen, destino, resultado, monedaDestino);

            return resultado.value;
        });
    }
}