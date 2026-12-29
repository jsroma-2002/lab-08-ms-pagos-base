package com.nttdata.taller.pagos.domain.model;

public record ResultadoValidacion(boolean aprobado, String motivo) {

    public static ResultadoValidacion aprobada() {
        return new ResultadoValidacion(true, "Pago dentro de los parámetros");
    }

    public static ResultadoValidacion rechazada(String motivo) {
        return new ResultadoValidacion(false, motivo);
    }
}
