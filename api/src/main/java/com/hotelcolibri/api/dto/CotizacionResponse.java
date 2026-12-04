package com.hotelcolibri.api.dto;

import java.math.BigDecimal;

public class CotizacionResponse {

    private BigDecimal monto;
    private String moneda;
    private BigDecimal totalMxn;

    public CotizacionResponse(BigDecimal monto, String moneda, BigDecimal totalMxn) {
        this.monto = monto;
        this.moneda = moneda;
        this.totalMxn = totalMxn;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getTotalMxn() {
        return totalMxn;
    }
}
