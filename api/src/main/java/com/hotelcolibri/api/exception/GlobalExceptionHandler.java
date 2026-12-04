package com.hotelcolibri.api.exception;

import java.sql.SQLException;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final int MYSQL_DUPLICATE_ENTRY_ERROR = 1062;

    @ExceptionHandler(DatosInvalidosException.class)
    public ProblemDetail manejarDatosInvalidosException(DatosInvalidosException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarRecursoNoEncontradoException(RecursoNoEncontradoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail manejarConflictoException(ConflictoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail manejarReglaNegocioException(ReglaNegocioException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    @ExceptionHandler(ServicioExternoException.class)
    public ProblemDetail manejarServicioExternoException(ServicioExternoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ProblemDetail manejarServicioNoDisponible(ServicioNoDisponibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridadDatos(DataIntegrityViolationException e) {
        if (esViolacionUnicidadMySql(e)) {
            return ProblemDetail.forStatusAndDetail(
                    HttpStatus.CONFLICT,
                    "Ya existe un registro con los datos únicos proporcionados");
        }
        throw e;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException e) {
        String detalle = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .filter(mensaje -> mensaje != null && !mensaje.isBlank())
                .distinct()
                .collect(Collectors.joining("; "));

        if (detalle.isBlank()) {
            detalle = "Los datos proporcionados no son válidos";
        }

        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ProblemDetail manejarSolicitudInvalida() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos incorrectos o incompletos");
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail manejarValidacionParametros(HandlerMethodValidationException e) {
        return ProblemDetail.forStatusAndDetail(
                e.getStatusCode(),
                e.isForReturnValue()
                        ? "Error de validación de la respuesta"
                        : "Los parámetros proporcionados no son válidos");
    }

    private boolean esViolacionUnicidadMySql(Throwable error) {
        while (error != null) {
            if (error instanceof SQLException sqlException
                    && sqlException.getErrorCode() == MYSQL_DUPLICATE_ENTRY_ERROR) {
                return true;
            }
            error = error.getCause();
        }
        return false;
    }
}
