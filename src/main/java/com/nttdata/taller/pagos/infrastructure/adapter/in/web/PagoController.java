package com.nttdata.taller.pagos.infrastructure.adapter.in.web;

import com.nttdata.taller.pagos.application.port.in.ConsultarCredencialUseCase;
import com.nttdata.taller.pagos.application.port.in.ConsultarParametrosUseCase;
import com.nttdata.taller.pagos.application.port.in.ValidarPagoUseCase;
import com.nttdata.taller.pagos.domain.model.ParametrosPago;
import com.nttdata.taller.pagos.domain.model.ResultadoValidacion;
import com.nttdata.taller.pagos.infrastructure.adapter.in.web.dto.CredencialResponse;
import com.nttdata.taller.pagos.infrastructure.adapter.in.web.dto.ValidarPagoRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador de entrada: solo conoce los puertos de entrada, nunca Vault ni el ConfigMap. */
@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final ConsultarParametrosUseCase consultarParametros;
    private final ConsultarCredencialUseCase consultarCredencial;
    private final ValidarPagoUseCase validarPago;

    public PagoController(ConsultarParametrosUseCase consultarParametros,
                          ConsultarCredencialUseCase consultarCredencial,
                          ValidarPagoUseCase validarPago) {
        this.consultarParametros = consultarParametros;
        this.consultarCredencial = consultarCredencial;
        this.validarPago = validarPago;
    }

    @GetMapping("/parametros")
    public ParametrosPago parametros() {
        return consultarParametros.consultarParametros();
    }

    @GetMapping("/credencial")
    public CredencialResponse credencial() {
        return CredencialResponse.desde(consultarCredencial.consultarCredencial());
    }

    @PostMapping("/validar")
    public ResultadoValidacion validar(@RequestBody ValidarPagoRequest request) {
        return validarPago.validar(request.aDominio());
    }
}
