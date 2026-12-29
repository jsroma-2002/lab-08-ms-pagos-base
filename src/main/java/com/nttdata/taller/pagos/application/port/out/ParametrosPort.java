package com.nttdata.taller.pagos.application.port.out;

import com.nttdata.taller.pagos.domain.model.ParametrosPago;

/** Puerto de salida: de dónde salen los parámetros es decisión del adaptador. */
@FunctionalInterface
public interface ParametrosPort {

    ParametrosPago obtenerParametros();
}
