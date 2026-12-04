package com.hotelcolibri.api.exception;

public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje){
        super(mensaje);
    }

}