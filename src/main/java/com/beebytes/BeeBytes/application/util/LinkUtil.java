package com.beebytes.BeeBytes.application.util;

import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;

import java.net.URI;
import java.net.URISyntaxException;

/** Valida links anexados às tarefas: só http(s) com host válido (barra javascript:, data: etc.). */
public final class LinkUtil {

    public static final int TAMANHO_MAXIMO = 500;

    private LinkUtil() {
    }

    public static String validar(String bruto) {
        if (bruto == null || bruto.isBlank()) {
            throw new RegraNegocioException("Link inválido.");
        }
        String url = bruto.trim();
        if (url.length() > TAMANHO_MAXIMO) {
            throw new RegraNegocioException("Link muito longo (máximo de " + TAMANHO_MAXIMO + " caracteres).");
        }
        try {
            URI uri = new URI(url);
            String esquema = uri.getScheme();
            boolean http = "http".equalsIgnoreCase(esquema) || "https".equalsIgnoreCase(esquema);
            if (!http || uri.getHost() == null || !uri.getHost().contains(".")) {
                throw new RegraNegocioException("Link inválido.");
            }
            return url;
        } catch (URISyntaxException e) {
            throw new RegraNegocioException("Link inválido.");
        }
    }
}