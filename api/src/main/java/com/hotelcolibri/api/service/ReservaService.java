package com.hotelcolibri.api.service;

import com.hotelcolibri.api.dto.*;
import com.hotelcolibri.api.exception.*;
import com.hotelcolibri.api.model.*;
import com.hotelcolibri.api.repository.*;
import com.hotelcolibri.api.soap.DivisasClient;
import com.hotelcolibri.api.soap.PagosClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class ReservaService {
    private final ReservaRepository reservas;
    private final HabitacionRepository habitaciones;
    private final HuespedRepository huespedes;
    private final DivisasClient divisas;
    private final PagosClient pagos;

    public ReservaService(ReservaRepository reservas, HabitacionRepository habitaciones,
                          HuespedRepository huespedes, DivisasClient divisas, PagosClient pagos) {
        this.reservas = reservas;
        this.habitaciones = habitaciones;
        this.huespedes = huespedes;
        this.divisas = divisas;
        this.pagos = pagos;
    }

    public ReservaLd crear(CrearReservaRequest datos) {
        validarFechas(datos.fechaEntrada(), datos.fechaSalida());
        validarCantidad(datos.numeroHuespedes());
        // Bloquea la habitación antes de comprobar disponibilidad y crear la reserva.
        Habitacion habitacion = habitaciones.buscarParaActualizar(datos.habitacionId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Habitación inexistente"));
        Huesped huesped = huespedes.findById(datos.huespedId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Huésped inexistente"));
        if (!Boolean.TRUE.equals(habitacion.getActiva())) {
            throw new ReglaNegocioException("La habitación está inactiva");
        }
        if (datos.numeroHuespedes() > habitacion.getCapacidad()) {
            throw new ReglaNegocioException("Capacidad de la habitación excedida");
        }
        if (reservas.existsByHabitacion_IdAndEstadoNotAndFechaEntradaLessThanAndFechaSalidaGreaterThan(
                habitacion.getId(), EstadoReserva.CANCELADA, datos.fechaSalida(), datos.fechaEntrada())) {
            throw new ConflictoException("La habitación está ocupada en esas fechas");
        }
        long noches = ChronoUnit.DAYS.between(datos.fechaEntrada(), datos.fechaSalida());
        Reserva reserva = new Reserva();
        reserva.setHabitacion(habitacion);
        reserva.setHuesped(huesped);
        reserva.setFechaEntrada(datos.fechaEntrada());
        reserva.setFechaSalida(datos.fechaSalida());
        reserva.setNumeroHuespedes(datos.numeroHuespedes());
        reserva.setEstado(EstadoReserva.PENDIENTE);
        reserva.setTotalMxn(habitacion.getPrecioPorNoche().multiply(BigDecimal.valueOf(noches)));
        return ReservaLd.desde(reservas.saveAndFlush(reserva));
    }

    @Transactional(readOnly = true)
    public ReservaLd obtener(Long id) {
        return ReservaLd.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ReservaLd> listar(EstadoReserva estado, Long huespedId) {
        List<Reserva> resultado;
        if (estado != null && huespedId != null) {
            resultado = reservas.findByEstadoAndHuesped_Id(estado, huespedId);
        } else if (estado != null) {
            resultado = reservas.findByEstado(estado);
        } else if (huespedId != null) {
            resultado = reservas.findByHuesped_Id(huespedId);
        } else {
            resultado = reservas.findAll();
        }
        return resultado.stream().map(ReservaLd::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<HabitacionLd> disponibles(LocalDate entrada, LocalDate salida, Integer numeroHuespedes) {
        validarFechas(entrada, salida);
        validarCantidad(numeroHuespedes);
        return habitaciones.buscarDisponibles(entrada, salida, numeroHuespedes, EstadoReserva.CANCELADA)
                .stream().map(HabitacionLd::desde).toList();
    }

    @Transactional(readOnly = true)
    public CotizacionLd cotizar(Long id, String monedaSolicitada) {
        Reserva reserva = buscar(id);
        String moneda = validarMoneda(monedaSolicitada);
        BigDecimal monto = divisas.convertir(reserva.getTotalMxn(), "MXN", moneda);
        return CotizacionLd.desde(id, monto, moneda, reserva.getTotalMxn());
    }

    public ReservaLd pagar(Long id, PagarReservaRequest datos) {
        Reserva reserva = buscarParaActualizar(id);
        exigirEstado(reserva, EstadoReserva.PENDIENTE);
        String moneda = validarMoneda(datos.moneda());
        BigDecimal monto = moneda.equals("MXN") ? reserva.getTotalMxn()
                : divisas.convertir(reserva.getTotalMxn(), "MXN", moneda);
        String folio = pagos.autorizarPago("RES-" + id, monto, moneda, datos.tokenTarjeta());
        if (folio == null || folio.isBlank()) {
            throw new ServicioExternoException("El servicio de pagos no devolvió un folio válido");
        }
        // Solo se cambia el estado después de una autorización exitosa.
        reserva.setFolio_pago(folio);
        reserva.setMoneda_pago(moneda);
        reserva.setMontoPagado(monto);
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        // Una transacción JPA no revierte el cobro SOAP si falla el commit de MySQL.
        return ReservaLd.desde(reservas.saveAndFlush(reserva));
    }

    public ReservaLd facturar(Long id, FacturarReservaRequest datos) {
        Reserva reserva = buscarParaActualizar(id);
        if (!Set.of(EstadoReserva.CONFIRMADA, EstadoReserva.EN_CURSO, EstadoReserva.FINALIZADA)
                .contains(reserva.getEstado()) || reserva.getFolio_pago() == null) {
            throw new ConflictoException("La reserva no es facturable en su estado actual");
        }
        if (reserva.getFolioFactura() != null) {
            throw new ConflictoException("La reserva ya tiene una factura");
        }
        String folio = pagos.emitirFactura(reserva.getFolio_pago(), datos.rfc(), datos.razonSocial());
        if (folio == null || folio.isBlank()) {
            throw new ServicioExternoException("El servicio de pagos no devolvió un folio de factura válido");
        }
        reserva.setFolioFactura(folio);
        return ReservaLd.desde(reservas.saveAndFlush(reserva));
    }

    public ReservaLd cambiarEstado(Long id, EstadoReserva destino) {
        Reserva reserva = buscarParaActualizar(id);
        EstadoReserva actual = reserva.getEstado();
        switch (destino) {
            case CANCELADA -> {
                if (actual == EstadoReserva.CONFIRMADA) {
                    if (reserva.getFolio_pago() == null) {
                        throw new ConflictoException("La reserva confirmada no tiene folio de pago");
                    }
                    if (!pagos.reembolsarPago(reserva.getFolio_pago())) {
                        throw new ServicioExternoException("No se confirmó el reembolso");
                    }
                } else if (actual != EstadoReserva.PENDIENTE) {
                    throw transicionInvalida(actual, destino);
                }
            }
            case EN_CURSO -> exigirEstado(reserva, EstadoReserva.CONFIRMADA);
            case FINALIZADA -> exigirEstado(reserva, EstadoReserva.EN_CURSO);
            default -> throw transicionInvalida(actual, destino);
        }
        reserva.setEstado(destino);
        return ReservaLd.desde(reservas.saveAndFlush(reserva));
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la reserva con id: " + id));
    }

    private Reserva buscarParaActualizar(Long id) {
        return reservas.buscarParaActualizar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la reserva con id: " + id));
    }

    private void validarFechas(LocalDate entrada, LocalDate salida) {
        if (entrada == null || salida == null || entrada.isBefore(LocalDate.now()) || !salida.isAfter(entrada)) {
            throw new DatosInvalidosException("La entrada no puede estar en el pasado y la salida debe ser posterior");
        }
    }

    private void validarCantidad(Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new DatosInvalidosException("El número de huéspedes debe ser positivo");
        }
    }

    private String validarMoneda(String valor) {
        String moneda = valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
        if (moneda.isBlank()) {
            throw new DatosInvalidosException("La moneda es obligatoria");
        }
        // Divisas valida las monedas soportadas; SoapExecutor traduce su Fault a HTTP 400.
        return moneda;
    }

    private void exigirEstado(Reserva reserva, EstadoReserva requerido) {
        if (reserva.getEstado() != requerido) {
            throw new ConflictoException("La operación requiere estado " + requerido
                    + "; estado actual: " + reserva.getEstado());
        }
    }

    private ConflictoException transicionInvalida(EstadoReserva actual, EstadoReserva destino) {
        return new ConflictoException("Transición inválida: " + actual + " a " + destino);
    }
}
