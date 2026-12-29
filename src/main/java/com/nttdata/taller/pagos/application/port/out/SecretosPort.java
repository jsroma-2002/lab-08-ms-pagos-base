package com.nttdata.taller.pagos.application.port.out;

import com.nttdata.taller.pagos.domain.model.Credencial;
import java.util.Optional;

/** Puerto de salida: de dónde sale el secreto es decisión del adaptador. */
@FunctionalInterface
public interface SecretosPort {

    /** Vacío si el secreto no existe. */
    Optional<Credencial> obtenerCredencial();
}
