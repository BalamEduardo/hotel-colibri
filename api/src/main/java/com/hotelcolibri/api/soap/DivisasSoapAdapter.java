package com.hotelcolibri.api.soap;

import com.hotelcolibri.api.exception.ServicioExternoException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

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

            BigDecimal montoConvertido = resultado.value;
            if (montoConvertido == null || montoConvertido.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ServicioExternoException(
                        "El servicio de divisas devolvió un monto inválido");
            }

            if (monedaDestino.value != null) {
                String monedaRecibida = monedaDestino.value.trim().toUpperCase(Locale.ROOT);
                String monedaSolicitada = destino == null ? "" : destino.trim().toUpperCase(Locale.ROOT);
                if (monedaRecibida.isEmpty() || !monedaRecibida.equals(monedaSolicitada)) {
                    throw new ServicioExternoException(
                            "La moneda devuelta por el servicio de divisas no coincide con la solicitada");
                }
            }

            return montoConvertido;
        });
    }
}