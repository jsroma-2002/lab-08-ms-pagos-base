package com.nttdata.taller.pagos.infrastructure.adapter.out.configmap;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Claves pagos.* del application.yml que entrega el ConfigMap (pagos.monto-maximo -> montoMaximo). */
@ConfigurationProperties(prefix = "pagos")
public record PagosProperties(String ambiente, String moneda, BigDecimal montoMaximo) {
}
