package com.nttdata.taller.pagos.domain.model;

import java.math.BigDecimal;

/** Parámetros del negocio. El dominio no sabe que llegan desde un ConfigMap. */
public record ParametrosPago(String ambiente, String moneda, BigDecimal montoMaximo) {

    public ResultadoValidacion evaluar(Pago pago) {
        if (!moneda.equalsIgnoreCase(pago.moneda())) {
            return ResultadoValidacion.rechazada("Moneda no permitida: se espera " + moneda);
        }
        if (pago.monto().compareTo(montoMaximo) > 0) {
            return ResultadoValidacion.rechazada("El monto supera el máximo permitido de " + montoMaximo);
        }
        return ResultadoValidacion.aprobada();
    }
}
