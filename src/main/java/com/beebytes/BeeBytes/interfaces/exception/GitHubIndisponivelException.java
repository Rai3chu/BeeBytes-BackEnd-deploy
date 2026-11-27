package com.beebytes.BeeBytes.interfaces.exception;

public class GitHubIndisponivelException extends RuntimeException {
    public GitHubIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
