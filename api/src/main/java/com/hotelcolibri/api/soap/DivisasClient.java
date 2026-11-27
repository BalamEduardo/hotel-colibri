package com.hotelcolibri.api.soap;

import java.math.BigDecimal;
import java.util.List;

public interface DivisasClient {

    List<String> listarMonedas();

    BigDecimal obtenerTipoCambio(String origen, String destino);

    BigDecimal convertir(BigDecimal monto, String origen, String destino);


}
