package com.beebytes.BeeBytes.interfaces.exception;

public class PostagemNaoEncontradaException extends RuntimeException {
    public PostagemNaoEncontradaException(Long idPostagem) {

        super("Postagem "+ idPostagem + " não encontrada.");
    }
}
