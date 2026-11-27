package com.beebytes.BeeBytes.interfaces.exception;

public class UrlPullRequestInvalidaException extends RegraNegocioException {
    public UrlPullRequestInvalidaException() {
        super("URL de Pull Request inválida. Use o formato "
                + "https://github.com/{proprietario}/{repositorio}/pull/{numero}.");
    }
}
