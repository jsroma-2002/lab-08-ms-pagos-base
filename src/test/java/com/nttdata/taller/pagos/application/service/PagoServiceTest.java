package com.nttdata.taller.pagos.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nttdata.taller.pagos.domain.exception.SecretoNoEncontradoException;
import com.nttdata.taller.pagos.domain.model.Credencial;
import com.nttdata.taller.pagos.domain.model.ParametrosPago;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Ventaja del hexágono: los puertos se reemplazan por lambdas, sin Spring, Kubernetes ni Vault. */
class PagoServiceTest {

    private static final ParametrosPago PARAMETROS = new ParametrosPago("local", "USD", BigDecimal.TEN);

    @Test
    @DisplayName("TODO 4: devuelve la credencial que entrega el puerto")
    void devuelveLaCredencial() {
        Credencial esperada = new Credencial("demo-9f3a7c21", 2);
        PagoService service = new PagoService(() -> PARAMETROS, () -> Optional.of(esperada));

        assertEquals(esperada, service.consultarCredencial());
    }

    @Test
    @DisplayName("TODO 4: lanza SecretoNoEncontradoException si el puerto no la encuentra")
    void fallaSiNoExisteLaCredencial() {
        PagoService service = new PagoService(() -> PARAMETROS, Optional::empty);

        assertThrows(SecretoNoEncontradoException.class, service::consultarCredencial);
    }
}
