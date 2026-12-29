package com.nttdata.taller.pagos.domain.model;

/** Credencial del proveedor de pagos. El dominio no sabe que llega desde Vault. */
public record Credencial(String apiKey, int version) {

    private static final String MASCARA = "****";
    private static final int VISIBLES = 4;

    /** Devuelve la máscara seguida solo de los últimos 4 caracteres: ****7c21 */
    public String enmascarada() {
        // TODO 3: si apiKey tiene 8 caracteres o menos, devolver solo MASCARA.
        //         En otro caso, devolver MASCARA + los últimos VISIBLES caracteres.
        return apiKey.length() <= 8 ? MASCARA : MASCARA + apiKey.substring(apiKey.length() - VISIBLES);
    }

    /** Un record imprime todos sus campos: se redefine para no filtrar el secreto en los logs. */
    @Override
    public String toString() {
        return "Credencial[apiKey=" + MASCARA + ", version=" + version + "]";
    }
}
