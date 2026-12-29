package com.nttdata.taller.pagos.infrastructure.config;

import com.nttdata.taller.pagos.application.port.out.ParametrosPort;
import com.nttdata.taller.pagos.application.port.out.SecretosPort;
import com.nttdata.taller.pagos.application.service.PagoService;
import com.nttdata.taller.pagos.infrastructure.adapter.out.configmap.PagosProperties;
import com.nttdata.taller.pagos.infrastructure.adapter.out.vault.VaultProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Une el núcleo con los adaptadores: PagoService no lleva anotaciones de Spring. */
@Configuration
@EnableConfigurationProperties({PagosProperties.class, VaultProperties.class})
public class BeansConfig {

    @Bean
    public PagoService pagoService(ParametrosPort parametrosPort, SecretosPort secretosPort) {
        return new PagoService(parametrosPort, secretosPort);
    }
}
