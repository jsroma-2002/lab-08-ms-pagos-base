package com.nttdata.taller.pagos.infrastructure.adapter.in.web.dto;

import com.nttdata.taller.pagos.domain.model.Credencial;

/** Solo sale la api-key enmascarada: el valor real nunca llega a la respuesta. */
public record CredencialResponse(String apiKey, int version) {

    public static CredencialResponse desde(Credencial credencial) {
        return new CredencialResponse(credencial.enmascarada(), credencial.version());
    }
}
