package com.nttdata.taller.pagos.infrastructure.adapter.out.configmap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nttdata.taller.pagos.domain.exception.ConfiguracionInvalidaException;
import com.nttdata.taller.pagos.domain.model.ParametrosPago;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ParametrosConfigMapAdapterTest {

    @Test
    @DisplayName("TODO 2: traduce las propiedades al modelo del dominio")
    void traduceLasPropiedades() {
        var adapter = new ParametrosConfigMapAdapter(new PagosProperties("local", "USD", BigDecimal.TEN));

        assertEquals(new ParametrosPago("local", "USD", BigDecimal.TEN), adapter.obtenerParametros());
    }

    @Test
    @DisplayName("Avisa si falta una clave en el ConfigMap")
    void avisaSiFaltaUnaClave() {
        var adapter = new ParametrosConfigMapAdapter(new PagosProperties("local", "USD", null));

        assertThrows(ConfiguracionInvalidaException.class, adapter::obtenerParametros);
    }
}
