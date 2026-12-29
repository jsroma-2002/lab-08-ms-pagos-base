package com.nttdata.taller.pagos.infrastructure.adapter.out.vault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.taller.pagos.domain.exception.AlmacenSecretosNoDisponibleException;
import com.nttdata.taller.pagos.domain.model.Credencial;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Usa un servidor HTTP local que responde como Vault: no hace falta tener Vault levantado. */
class VaultSecretosAdapterTest {

    private HttpServer vault;
    private volatile int estado = 200;
    private volatile String cuerpo = """
            {"data":{"data":{"api-key":"demo-9f3a7c21"},"metadata":{"version":3}}}""";

    @BeforeEach
    void levantarVaultSimulado() throws IOException {
        vault = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        vault.createContext("/", peticion -> {
            boolean rutaCorrecta = "/v1/secret/data/pagos/ms-pagos".equals(peticion.getRequestURI().getPath());
            boolean tokenCorrecto = "token-prueba".equals(peticion.getRequestHeaders().getFirst("X-Vault-Token"));
            int codigo = !tokenCorrecto ? 403 : !rutaCorrecta ? 404 : estado;
            byte[] bytes = (codigo == 200 ? cuerpo : "{\"errors\":[]}").getBytes(StandardCharsets.UTF_8);
            peticion.sendResponseHeaders(codigo, bytes.length);
            peticion.getResponseBody().write(bytes);
            peticion.close();
        });
        vault.start();
    }

    @AfterEach
    void apagarVaultSimulado() {
        vault.stop(0);
    }

    @Test
    @DisplayName("TODO 5: lee la api-key y su versión")
    void leeLaCredencial() {
        assertEquals(Optional.of(new Credencial("demo-9f3a7c21", 3)), adapter("token-prueba").obtenerCredencial());
    }

    @Test
    @DisplayName("TODO 5: vacío si el secreto no tiene la key api-key")
    void vacioSiFaltaLaKey() {
        cuerpo = """
                {"data":{"data":{"otra":"x"},"metadata":{"version":1}}}""";
        assertEquals(Optional.empty(), adapter("token-prueba").obtenerCredencial());
    }

    @Test
    @DisplayName("TODO 5: vacío si Vault responde 404")
    void vacioSiNoExisteElSecreto() {
        estado = 404;
        assertEquals(Optional.empty(), adapter("token-prueba").obtenerCredencial());
    }

    @Test
    @DisplayName("TODO 5: avisa si Vault rechaza el token")
    void avisaSiElTokenNoEsValido() {
        assertThrows(AlmacenSecretosNoDisponibleException.class, adapter("otro")::obtenerCredencial);
    }

    @Test
    @DisplayName("Avisa si falta VAULT_TOKEN")
    void avisaSiFaltaElToken() {
        assertThrows(AlmacenSecretosNoDisponibleException.class, adapter("")::obtenerCredencial);
    }

    private VaultSecretosAdapter adapter(String token) {
        String url = "http://localhost:" + vault.getAddress().getPort();
        return new VaultSecretosAdapter(new VaultProperties(url, token, "secret", "pagos/ms-pagos"), new ObjectMapper());
    }
}
