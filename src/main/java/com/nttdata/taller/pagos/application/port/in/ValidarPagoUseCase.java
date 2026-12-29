package com.nttdata.taller.pagos.application.port.in;

import com.nttdata.taller.pagos.domain.model.Pago;
import com.nttdata.taller.pagos.domain.model.ResultadoValidacion;

public interface ValidarPagoUseCase {

    ResultadoValidacion validar(Pago pago);
}
