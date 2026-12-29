package com.nttdata.taller.pagos.infrastructure.adapter.in.web;

import com.nttdata.taller.pagos.domain.exception.AlmacenSecretosNoDisponibleException;
import com.nttdata.taller.pagos.domain.exception.ConfiguracionInvalidaException;
import com.nttdata.taller.pagos.domain.exception.PagoInvalidoException;
import com.nttdata.taller.pagos.domain.exception.SecretoNoEncontradoException;
import com.nttdata.taller.pagos.infrastructure.adapter.in.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduce errores de la petición y del dominio sin exponer detalles de los servicios internos. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(SecretoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado() {
        return responder(HttpStatus.NOT_FOUND, "No se encontró la credencial del proveedor de pagos");
    }

    @ExceptionHandler(AlmacenSecretosNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> noDisponible() {
        return responder(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar la credencial en este momento");
    }

    @ExceptionHandler(ConfiguracionInvalidaException.class)
    public ResponseEntity<ErrorResponse> configuracion() {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "La configuración de pagos está incompleta o es inválida");
    }

    @ExceptionHandler(PagoInvalidoException.class)
    public ResponseEntity<ErrorResponse> pagoInvalido(PagoInvalidoException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> cuerpoInvalido() {
        return responder(HttpStatus.BAD_REQUEST, "Envía un objeto JSON con un monto numérico y una moneda");
    }

    /** Mientras quede un TODO en el camino, el endpoint responde 501 e indica cuál falta. */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<ErrorResponse> pendiente(UnsupportedOperationException e) {
        return responder(HttpStatus.NOT_IMPLEMENTED, e.getMessage());
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorResponse(estado.value(), mensaje));
    }
}
