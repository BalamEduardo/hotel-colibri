package com.hotelcolibri.api.service;

import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.model.TipoHabitacion;
import com.hotelcolibri.api.repository.HabitacionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final HabitacionRepository habitacionRepository;

    public DatosIniciales(HabitacionRepository habitacionRepository) {
        this.habitacionRepository = habitacionRepository;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("101", TipoHabitacion.SENCILLA, 1, "1200.00");
        crearSiNoExiste("102", TipoHabitacion.DOBLE, 2, "1800.00");
        crearSiNoExiste("201", TipoHabitacion.SUITE, 4, "3500.00");
    }

    private void crearSiNoExiste(String numero, TipoHabitacion tipo,
                                 int capacidad, String precio) {
        if (habitacionRepository.existsByNumero(numero)) {
            return;
        }
        Habitacion habitacion = new Habitacion();
        habitacion.setNumero(numero);
        habitacion.setTipo(tipo);
        habitacion.setCapacidad(capacidad);
        habitacion.setPrecioPorNoche(new BigDecimal(precio));
        habitacionRepository.save(habitacion);
    }
}