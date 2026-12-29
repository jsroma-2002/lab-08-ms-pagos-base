package com.nttdata.taller.pagos.domain.exception;

/** Falta un parámetro obligatorio de configuración. */
public class ConfiguracionInvalidaException extends RuntimeException {

    public ConfiguracionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
