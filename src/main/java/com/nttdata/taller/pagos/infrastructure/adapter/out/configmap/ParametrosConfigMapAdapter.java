package com.nttdata.taller.pagos.infrastructure.adapter.out.configmap;

import com.nttdata.taller.pagos.application.port.out.ParametrosPort;
import com.nttdata.taller.pagos.domain.exception.ConfiguracionInvalidaException;
import com.nttdata.taller.pagos.domain.model.ParametrosPago;
import org.springframework.stereotype.Component;

/** Adaptador de salida: traduce las propiedades del ConfigMap al modelo del dominio. */
@Component
public class ParametrosConfigMapAdapter implements ParametrosPort {

    private final PagosProperties properties;

    public ParametrosConfigMapAdapter(PagosProperties properties) {
        this.properties = properties;
    }

    @Override
    public ParametrosPago obtenerParametros() {
        if (properties.ambiente() == null || properties.moneda() == null || properties.montoMaximo() == null) {
            throw new ConfiguracionInvalidaException(
                    "Faltan claves en la configuración: pagos.ambiente, pagos.moneda o pagos.monto-maximo");
        }
        // TODO 2: devolver un ParametrosPago construido con los valores de properties.
        throw new UnsupportedOperationException("TODO 2: mapear PagosProperties a ParametrosPago");
    }
}
