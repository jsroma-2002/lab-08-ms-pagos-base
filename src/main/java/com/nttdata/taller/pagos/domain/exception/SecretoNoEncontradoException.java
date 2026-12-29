package com.nttdata.taller.pagos.domain.exception;

/** El secreto no existe en el almacén. */
public class SecretoNoEncontradoException extends RuntimeException {

    public SecretoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
