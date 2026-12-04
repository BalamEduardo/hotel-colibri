package com.hotelcolibri.api.dto;

import com.hotelcolibri.api.model.EstadoReserva;

public class CambiarEstadoReservaRequest {

    private EstadoReserva estado;

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }
}
