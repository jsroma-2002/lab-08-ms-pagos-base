package com.nttdata.taller.pagos.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CredencialTest {

    @Test
    @DisplayName("TODO 3: muestra solo los últimos 4 caracteres")
    void enmascaraLaApiKey() {
        assertEquals("****7c21", new Credencial("demo-9f3a7c21", 1).enmascarada());
    }

    @Test
    @DisplayName("TODO 3: una api-key corta se oculta por completo")
    void ocultaPorCompletoUnaApiKeyCorta() {
        assertEquals("****", new Credencial("12345678", 1).enmascarada());
    }

    @Test
    @DisplayName("toString no filtra el secreto")
    void toStringNoFiltraElSecreto() {
        assertFalse(new Credencial("demo-9f3a7c21", 1).toString().contains("7c21"));
    }
}
