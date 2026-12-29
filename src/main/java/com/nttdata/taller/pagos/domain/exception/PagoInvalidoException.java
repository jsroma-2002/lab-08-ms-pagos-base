package com.nttdata.taller.pagos.domain.exception;

/** Datos inválidos que impiden construir el pago. */
public class PagoInvalidoException extends IllegalArgumentException {

    public PagoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
