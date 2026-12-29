package com.nttdata.taller.pagos.domain.model;

import java.math.BigDecimal;

/** Pago que se quiere validar. No existe un Pago con datos inválidos. */
public record Pago(BigDecimal monto, String moneda) {

    public Pago {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto es obligatorio y debe ser mayor que cero");
        }
        if (moneda == null || moneda.isBlank()) {
            throw new IllegalArgumentException("La moneda es obligatoria");
        }
    }
}
