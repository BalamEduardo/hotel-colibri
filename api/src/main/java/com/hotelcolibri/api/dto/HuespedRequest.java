package com.hotelcolibri.api.dto;

import com.hotelcolibri.api.model.Huesped;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record HuespedRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido") String correo,
        String telefono) {

    public Huesped aEntidad() {
        Huesped huesped = new Huesped();
        huesped.setNombre(nombre);
        huesped.setCorreo(correo);
        huesped.setTelefono(telefono);
        return huesped;
    }
}
