package com.nttdata.taller.pagos.infrastructure.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.nttdata.taller.pagos.application.port.in.ConsultarCredencialUseCase;
import com.nttdata.taller.pagos.application.port.in.ConsultarParametrosUseCase;
import com.nttdata.taller.pagos.domain.exception.AlmacenSecretosNoDisponibleException;
import com.nttdata.taller.pagos.domain.exception.ConfiguracionInvalidaException;
import com.nttdata.taller.pagos.domain.exception.SecretoNoEncontradoException;
import com.nttdata.taller.pagos.domain.model.ParametrosPago;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

class ManejadorErroresTest {

    private static final ParametrosPago PARAMETROS = new ParametrosPago("local", "USD", new BigDecimal("1000"));
    private static final ConsultarCredencialUseCase SIN_CREDENCIAL = () -> {
        throw new SecretoNoEncontradoException("secret/pagos/ms-pagos");
    };

    private MockMvc api(ConsultarParametrosUseCase parametros, ConsultarCredencialUseCase credencial) {
        PagoController controller = new PagoController(parametros, credencial, PARAMETROS::evaluar);
        return standaloneSetup(controller).setControllerAdvice(new ManejadorErrores()).build();
    }

    private ResultActions validar(String cuerpo) throws Exception {
        return api(() -> PARAMETROS, SIN_CREDENCIAL).perform(post("/api/pagos/validar")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"moneda\":\"USD\"}", "{\"monto\":0,\"moneda\":\"USD\"}", "{\"monto\":-1,\"moneda\":\"USD\"}"})
    void rechazaMontoAusenteOCeroONegativo(String cuerpo) throws Exception {
        validar(cuerpo).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400))
                .andExpect(jsonPath("$.mensaje").value("El monto es obligatorio y debe ser mayor que cero"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"monto\":250}", "{\"monto\":250,\"moneda\":\"  \"}"})
    void rechazaMonedaAusenteOEnBlanco(String cuerpo) throws Exception {
        validar(cuerpo).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400))
                .andExpect(jsonPath("$.mensaje").value("La moneda es obligatoria"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "{\"monto\":\"abc\",\"moneda\":\"USD\"}"})
    void respondeConElMismoFormatoSiNoSePuedeLeerElCuerpo(String cuerpo) throws Exception {
        validar(cuerpo).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400))
                .andExpect(jsonPath("$.mensaje").value(containsString("JSON")));
    }

    @Test
    void superarElLimiteEsUnRechazoDeNegocio() throws Exception {
        validar("{\"monto\":1500,\"moneda\":\"USD\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(false))
                .andExpect(jsonPath("$.motivo").isNotEmpty());
    }

    @Test
    void credencialAusenteNoRevelaLaRuta() throws Exception {
        api(() -> PARAMETROS, SIN_CREDENCIAL).perform(get("/api/pagos/credencial"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(404))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(content().string(not(containsString("secret/pagos/ms-pagos"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Conexión fallida a http://vault.interno", "Token rechazado: token-de-prueba"})
    void protegeLosDetallesDeVault(String detalle) throws Exception {
        MockMvc mvc = api(() -> PARAMETROS, () -> {
            throw new AlmacenSecretosNoDisponibleException(detalle);
        });
        mvc.perform(get("/api/pagos/credencial")).andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value(503))
                .andExpect(jsonPath("$.mensaje").value("No se pudo consultar la credencial en este momento"));
    }

    @Test
    void configuracionIncompletaEsUnErrorDelServidor() throws Exception {
        MockMvc mvc = api(() -> {
            throw new ConfiguracionInvalidaException("Falta pagos.moneda");
        }, SIN_CREDENCIAL);
        mvc.perform(get("/api/pagos/parametros")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(500))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(content().string(not(containsString("pagos.moneda"))));
    }
}
