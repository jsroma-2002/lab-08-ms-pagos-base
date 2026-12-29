package com.nttdata.taller.pagos.application.service;

import com.nttdata.taller.pagos.application.port.in.ConsultarCredencialUseCase;
import com.nttdata.taller.pagos.application.port.in.ConsultarParametrosUseCase;
import com.nttdata.taller.pagos.application.port.in.ValidarPagoUseCase;
import com.nttdata.taller.pagos.application.port.out.ParametrosPort;
import com.nttdata.taller.pagos.application.port.out.SecretosPort;
import com.nttdata.taller.pagos.domain.exception.SecretoNoEncontradoException;
import com.nttdata.taller.pagos.domain.model.Credencial;
import com.nttdata.taller.pagos.domain.model.Pago;
import com.nttdata.taller.pagos.domain.model.ParametrosPago;
import com.nttdata.taller.pagos.domain.model.ResultadoValidacion;

/** Casos de uso. Java puro: ninguna clase de Spring, Kubernetes ni Vault. */
public class PagoService implements ConsultarParametrosUseCase, ConsultarCredencialUseCase, ValidarPagoUseCase {

    private final ParametrosPort parametrosPort;
    private final SecretosPort secretosPort;

    public PagoService(ParametrosPort parametrosPort, SecretosPort secretosPort) {
        this.parametrosPort = parametrosPort;
        this.secretosPort = secretosPort;
    }

    @Override
    public ParametrosPago consultarParametros() {
        return parametrosPort.obtenerParametros();
    }

    @Override
    public Credencial consultarCredencial() {
        // TODO 4: pedir la credencial a secretosPort y, si el Optional está vacío,
        //         lanzar SecretoNoEncontradoException (pista: orElseThrow).
        return secretosPort.obtenerCredencial().orElseThrow(() -> new SecretoNoEncontradoException("No se encontró la credencial en Vault"));
    }

    @Override
    public ResultadoValidacion validar(Pago pago) {
        return parametrosPort.obtenerParametros().evaluar(pago);
    }
}
