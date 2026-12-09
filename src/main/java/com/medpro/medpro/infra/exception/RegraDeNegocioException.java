package com.medpro.medpro.infra.exception;

/** Violação de regra de negócio. O TratadorDeErros a converte em 400 Bad Request. */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
