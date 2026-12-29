package com.nttdata.taller.pagos.domain.model;

import com.nttdata.taller.pagos.domain.exception.PagoInvalidoException;
import java.math.BigDecimal;

/** Pago que se quiere validar. No existe un Pago con datos inválidos. */
public record Pago(BigDecimal monto, String moneda) {

    public Pago {
        if (monto == null || monto.signum() <= 0) {
            throw new PagoInvalidoException("El monto es obligatorio y debe ser mayor que cero");
        }
        if (moneda == null || moneda.isBlank()) {
            throw new PagoInvalidoException("La moneda es obligatoria");
        }
    }
}
