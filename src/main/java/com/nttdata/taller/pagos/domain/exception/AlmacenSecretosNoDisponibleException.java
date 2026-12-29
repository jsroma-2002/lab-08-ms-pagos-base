package com.nttdata.taller.pagos.domain.exception;

/** El almacén de secretos no responde o rechaza la petición. */
public class AlmacenSecretosNoDisponibleException extends RuntimeException {

    public AlmacenSecretosNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
