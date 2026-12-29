package com.nttdata.taller.pagos.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ParametrosPagoTest {

    private final ParametrosPago parametros = new ParametrosPago("local", "USD", new BigDecimal("1000"));

    @Test
    void apruebaUnPagoIgualAlMaximo() {
        assertTrue(parametros.evaluar(new Pago(new BigDecimal("1000.00"), "USD")).aprobado());
    }

    @Test
    void rechazaUnPagoQueSuperaElMaximo() {
        assertFalse(parametros.evaluar(new Pago(new BigDecimal("1000.01"), "USD")).aprobado());
    }

    @Test
    void rechazaOtraMoneda() {
        assertFalse(parametros.evaluar(new Pago(BigDecimal.TEN, "EUR")).aprobado());
    }

    @Test
    void noPermiteUnMontoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Pago(new BigDecimal("-1"), "USD"));
    }
}
