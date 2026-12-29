package com.nttdata.taller.pagos.infrastructure.adapter.out.vault;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.taller.pagos.application.port.out.SecretosPort;
import com.nttdata.taller.pagos.domain.exception.AlmacenSecretosNoDisponibleException;
import com.nttdata.taller.pagos.domain.model.Credencial;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Adaptador de salida: lee el secreto por la API HTTP de Vault (motor kv-v2). */
@Component
public class VaultSecretosAdapter implements SecretosPort {

    private static final String KEY = "api-key";

    private final VaultProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public VaultSecretosAdapter(VaultProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<Credencial> obtenerCredencial() {
        if (properties.token() == null || properties.token().isBlank()) {
            throw new AlmacenSecretosNoDisponibleException("Falta la variable de entorno VAULT_TOKEN");
        }
        HttpResponse<String> respuesta = enviar(crearPeticion());
        return switch (respuesta.statusCode()) {
            case 200 -> leerCredencial(respuesta.body());
            case 404 -> Optional.empty();
            case 403 -> throw new AlmacenSecretosNoDisponibleException(
                    "Vault rechazó el token: no es válido o su política no permite leer la ruta");
            default -> throw new AlmacenSecretosNoDisponibleException(
                    "Vault respondió con el código " + respuesta.statusCode());
        };
    }

    private HttpRequest crearPeticion() {
        // TODO 5a: construir un GET a {url}/v1/{motor}/data/{ruta}
        //          (kv-v2 agrega "data" entre el motor y la ruta), con la cabecera
        //          X-Vault-Token y un timeout de 3 segundos.
        //          Pista: HttpRequest.newBuilder(URI.create(...)).header(...).timeout(...).GET().build()
        return HttpRequest.newBuilder(URI.create(properties.url() + "/v1/" + properties.motor() + "/data/" + properties.ruta()))
                .header("X-Vault-Token", properties.token())
                .timeout(Duration.ofSeconds(3))
                .GET()
                .build();
    }

    /** Respuesta de kv-v2: { "data": { "data": { "api-key": "..." }, "metadata": { "version": 1 } } } */
    private Optional<Credencial> leerCredencial(String json) {
        JsonNode data = parsear(json).path("data");
        // TODO 5b: si data.data no tiene la key "api-key" (constante KEY), devolver Optional.empty().
        //          Si la tiene, devolver un Optional con la Credencial: valor y metadata.version.
        //          Pista: data.path("data").path(KEY).asText() y data.path("metadata").path("version").asInt()
        JsonNode apiKeyEvent = data.path("data").path(KEY);
        if (apiKeyEvent.isMissingNode()) {
            return Optional.empty();
        }
        int version = data.path("metadata").path("version").asInt();
        return Optional.of(new Credencial(apiKeyEvent.asText(), version));
    }

    private JsonNode parsear(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (IOException e) {
            throw new AlmacenSecretosNoDisponibleException("Vault devolvió una respuesta que no se puede leer");
        }
    }

    private HttpResponse<String> enviar(HttpRequest peticion) {
        try {
            return httpClient.send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new AlmacenSecretosNoDisponibleException("No hay conexión con Vault en " + properties.url());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AlmacenSecretosNoDisponibleException("Se interrumpió la consulta a Vault");
        }
    }
}
