package com.hotelcolibri.api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotelcolibri.api.dto.CambiarEstadoReservaRequest;
import com.hotelcolibri.api.dto.CotizacionResponse;
import com.hotelcolibri.api.dto.CrearReservaRequest;
import com.hotelcolibri.api.dto.FacturarReservaRequest;
import com.hotelcolibri.api.dto.PagarReservaRequest;
import com.hotelcolibri.api.exception.ConflictoException;
import com.hotelcolibri.api.exception.DatosInvalidosException;
import com.hotelcolibri.api.exception.RecursoNoEncontradoException;
import com.hotelcolibri.api.exception.ReglaNegocioException;
import com.hotelcolibri.api.model.EstadoReserva;
import com.hotelcolibri.api.model.Habitacion;
import com.hotelcolibri.api.model.Huesped;
import com.hotelcolibri.api.model.Reserva;
import com.hotelcolibri.api.repository.HabitacionRepository;
import com.hotelcolibri.api.repository.HuespedRepository;
import com.hotelcolibri.api.repository.ReservaRepository;
import com.hotelcolibri.api.soap.DivisasClient;
import com.hotelcolibri.api.soap.PagosClient;

@Service
@Transactional
public class ReservaService {

    private static final Set<String> MONEDAS = Set.of("MXN", "USD", "EUR", "CAD");
    private static final Set<EstadoReserva> ESTADOS_FACTURABLES =
            EnumSet.of(EstadoReserva.CONFIRMADA, EstadoReserva.EN_CURSO, EstadoReserva.FINALIZADA);

    private final ReservaRepository reservaRepository;
    private final HabitacionRepository habitacionRepository;
    private final HuespedRepository huespedRepository;
    private final DivisasClient divisasClient;
    private final PagosClient pagosClient;

    public ReservaService(
            ReservaRepository reservaRepository,
            HabitacionRepository habitacionRepository,
            HuespedRepository huespedRepository,
            DivisasClient divisasClient,
            PagosClient pagosClient) {
        this.reservaRepository = reservaRepository;
        this.habitacionRepository = habitacionRepository;
        this.huespedRepository = huespedRepository;
        this.divisasClient = divisasClient;
        this.pagosClient = pagosClient;
    }

    @Transactional(readOnly = true)
    public List<Reserva> listar() {
        return reservaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Reserva obtener(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la reserva con id: " + id));
    }

    public Reserva crear(CrearReservaRequest request) {
        validarFechas(request.getFechaEntrada(), request.getFechaSalida());

        Habitacion habitacion = habitacionRepository.findById(request.getHabitacionId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la habitación con id: " + request.getHabitacionId()));
        Huesped huesped = huespedRepository.findById(request.getHuespedId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el huesped con id: " + request.getHuespedId()));

        if (!Boolean.TRUE.equals(habitacion.getActiva())) {
            throw new ReglaNegocioException("La habitación no está activa");
        }
        if (request.getNumeroHuespedes() > habitacion.getCapacidad()) {
            throw new ReglaNegocioException(
                    "El número de huéspedes excede la capacidad de la habitación");
        }
        if (reservaRepository.existeTraslape(
                habitacion.getId(),
                request.getFechaEntrada(),
                request.getFechaSalida(),
                EstadoReserva.CANCELADA)) {
            throw new ConflictoException("La habitación no está disponible en esas fechas");
        }

        long noches = ChronoUnit.DAYS.between(request.getFechaEntrada(), request.getFechaSalida());
        BigDecimal totalMxn = habitacion.getPrecioPorNoche()
                .multiply(BigDecimal.valueOf(noches));

        Reserva reserva = new Reserva();
        reserva.setHabitacion(habitacion);
        reserva.setHuesped(huesped);
        reserva.setFechaEntrada(request.getFechaEntrada());
        reserva.setFechaSalida(request.getFechaSalida());
        reserva.setNumeroHuespedes(request.getNumeroHuespedes());
        reserva.setEstado(EstadoReserva.PENDIENTE);
        reserva.setTotalMxn(totalMxn);
        return reservaRepository.save(reserva);
    }

    @Transactional(readOnly = true)
    public List<Habitacion> listarDisponibles(LocalDate fechaEntrada, LocalDate fechaSalida) {
        validarFechas(fechaEntrada, fechaSalida);
        return habitacionRepository.findByActivaTrue().stream()
                .filter(h -> !reservaRepository.existeTraslape(
                        h.getId(), fechaEntrada, fechaSalida, EstadoReserva.CANCELADA))
                .toList();
    }

    @Transactional(readOnly = true)
    public CotizacionResponse cotizar(Long id, String moneda) {
        Reserva reserva = obtener(id);
        String monedaNormalizada = normalizarMoneda(moneda);
        BigDecimal monto = "MXN".equals(monedaNormalizada)
                ? reserva.getTotalMxn()
                : divisasClient.convertir(reserva.getTotalMxn(), "MXN", monedaNormalizada);
        return new CotizacionResponse(monto, monedaNormalizada, reserva.getTotalMxn());
    }

    public Reserva pagar(Long id, PagarReservaRequest request) {
        Reserva reserva = obtener(id);
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ConflictoException("Solo se puede pagar una reserva en estado PENDIENTE");
        }

        String moneda = normalizarMoneda(request.getMoneda());
        BigDecimal monto = "MXN".equals(moneda)
                ? reserva.getTotalMxn()
                : divisasClient.convertir(reserva.getTotalMxn(), "MXN", moneda);

        String referencia = "RES-" + reserva.getId();
        String folio = pagosClient.autorizarPago(
                referencia, monto, moneda, request.getTokenTarjeta());

        reserva.setFolio_pago(folio);
        reserva.setMoneda_pago(moneda);
        reserva.setMontoPagado(monto);
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    public Reserva facturar(Long id, FacturarReservaRequest request) {
        Reserva reserva = obtener(id);
        if (!ESTADOS_FACTURABLES.contains(reserva.getEstado())) {
            throw new ConflictoException("La reserva no se puede facturar en su estado actual");
        }
        if (reserva.getFolio_pago() == null || reserva.getFolio_pago().isBlank()) {
            throw new ReglaNegocioException("La reserva no tiene un pago aprobado");
        }
        if (reserva.getFolioFactura() != null) {
            throw new ConflictoException("La reserva ya tiene factura");
        }

        String folioFactura = pagosClient.emitirFactura(
                reserva.getFolio_pago(), request.getRfc(), request.getRazonSocial());
        reserva.setFolioFactura(folioFactura);
        return reservaRepository.save(reserva);
    }

    public Reserva cambiarEstado(Long id, CambiarEstadoReservaRequest request) {
        Reserva reserva = obtener(id);
        EstadoReserva actual = reserva.getEstado();
        EstadoReserva destino = request.getEstado();

        if (destino == EstadoReserva.CONFIRMADA) {
            throw new ConflictoException("CONFIRMADA solo se obtiene mediante el pago");
        }

        if (destino == EstadoReserva.CANCELADA) {
            return cancelar(reserva);
        }
        if (destino == EstadoReserva.EN_CURSO) {
            if (actual != EstadoReserva.CONFIRMADA) {
                throw new ConflictoException("Solo una reserva CONFIRMADA puede hacer check-in");
            }
            reserva.setEstado(EstadoReserva.EN_CURSO);
            return reservaRepository.save(reserva);
        }
        if (destino == EstadoReserva.FINALIZADA) {
            if (actual != EstadoReserva.EN_CURSO) {
                throw new ConflictoException("Solo una reserva EN_CURSO puede hacer check-out");
            }
            reserva.setEstado(EstadoReserva.FINALIZADA);
            return reservaRepository.save(reserva);
        }

        throw new DatosInvalidosException("Transición de estado no soportada: " + destino);
    }

    private Reserva cancelar(Reserva reserva) {
        EstadoReserva actual = reserva.getEstado();
        if (actual == EstadoReserva.PENDIENTE) {
            reserva.setEstado(EstadoReserva.CANCELADA);
            return reservaRepository.save(reserva);
        }
        if (actual == EstadoReserva.CONFIRMADA) {
            if (reserva.getFolio_pago() == null || reserva.getFolio_pago().isBlank()) {
                throw new ReglaNegocioException("No hay folio de pago para reembolsar");
            }
            boolean reembolsado = pagosClient.reembolsarPago(reserva.getFolio_pago());
            if (!reembolsado) {
                throw new ReglaNegocioException("No se pudo reembolsar el pago");
            }
            reserva.setEstado(EstadoReserva.CANCELADA);
            return reservaRepository.save(reserva);
        }
        throw new ConflictoException("La reserva no se puede cancelar en su estado actual");
    }

    private void validarFechas(LocalDate entrada, LocalDate salida) {
        if (entrada == null || salida == null) {
            throw new DatosInvalidosException("Las fechas de entrada y salida son obligatorias");
        }
        if (entrada.isBefore(LocalDate.now())) {
            throw new DatosInvalidosException("La fecha de entrada no puede ser anterior a hoy");
        }
        if (!salida.isAfter(entrada)) {
            throw new DatosInvalidosException("La fecha de salida debe ser posterior a la de entrada");
        }
    }

    private String normalizarMoneda(String moneda) {
        if (moneda == null || moneda.isBlank()) {
            throw new DatosInvalidosException("La moneda es obligatoria");
        }
        String normalizada = moneda.trim().toUpperCase();
        if (!MONEDAS.contains(normalizada)) {
            throw new DatosInvalidosException("Moneda no soportada: " + moneda);
        }
        return normalizada;
    }
}
