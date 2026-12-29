package com.nttdata.taller.pagos.infrastructure.adapter.in.web;

import com.nttdata.taller.pagos.domain.exception.AlmacenSecretosNoDisponibleException;
import com.nttdata.taller.pagos.domain.exception.ConfiguracionInvalidaException;
import com.nttdata.taller.pagos.domain.exception.SecretoNoEncontradoException;
import com.nttdata.taller.pagos.infrastructure.adapter.in.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduce los errores del núcleo a códigos HTTP. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(SecretoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(SecretoNoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(AlmacenSecretosNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> noDisponible(AlmacenSecretosNoDisponibleException e) {
        return responder(HttpStatus.SERVICE_UNAVAILABLE, e);
    }

    @ExceptionHandler(ConfiguracionInvalidaException.class)
    public ResponseEntity<ErrorResponse> configuracion(ConfiguracionInvalidaException e) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, e);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> peticionInvalida(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e);
    }

    /** Mientras quede un TODO en el camino, el endpoint responde 501 e indica cuál falta. */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<ErrorResponse> pendiente(UnsupportedOperationException e) {
        return responder(HttpStatus.NOT_IMPLEMENTED, e);
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, RuntimeException e) {
        return ResponseEntity.status(estado).body(new ErrorResponse(estado.value(), e.getMessage()));
    }
}
