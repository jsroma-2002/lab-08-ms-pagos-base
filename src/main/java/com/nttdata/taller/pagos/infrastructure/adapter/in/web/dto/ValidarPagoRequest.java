package com.nttdata.taller.pagos.infrastructure.adapter.in.web.dto;

import com.nttdata.taller.pagos.domain.model.Pago;
import java.math.BigDecimal;

public record ValidarPagoRequest(BigDecimal monto, String moneda) {

    public Pago aDominio() {
        return new Pago(monto, moneda);
    }
}
