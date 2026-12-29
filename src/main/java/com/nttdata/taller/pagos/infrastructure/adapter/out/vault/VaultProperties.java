package com.nttdata.taller.pagos.infrastructure.adapter.out.vault;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Datos de conexión a Vault. El token llega por la variable de entorno VAULT_TOKEN. */
@ConfigurationProperties(prefix = "vault")
public record VaultProperties(String url, String token, String motor, String ruta) {

    /** Un record imprime todos sus campos: se redefine para no filtrar el token en los logs. */
    @Override
    public String toString() {
        return "VaultProperties[url=" + url + ", token=****, motor=" + motor + ", ruta=" + ruta + "]";
    }
}
