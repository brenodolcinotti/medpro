
package com.medpro.medpro.infra.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Void> tratarErro404() {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<DadosErroValidacao>> tratarErro400(
            MethodArgumentNotValidException exception) {

        var erros = exception.getFieldErrors();

        var dados = erros.stream()
                .map(DadosErroValidacao::new)
                .toList();

        return ResponseEntity.badRequest().body(dados);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<DadosErro> tratarErro401() {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new DadosErro("Login ou senha inválidos."));
    }

    /** Violação de regra de negócio: 400 com o corpo {"mensagem": "..."}. */
    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<DadosErro> tratarErroDeRegraDeNegocio(RegraDeNegocioException exception) {
        return ResponseEntity.badRequest().body(new DadosErro(exception.getMessage()));
    }

    /** Exclusão de paciente ou médico que ainda tem consultas vinculadas: 409, sem stack trace. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<DadosErro> tratarErroDeIntegridade() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new DadosErro("Não é possível excluir: há registros vinculados (por exemplo, consultas). Considere inativar o cadastro."));
    }

    /** Corpo ilegível ou valor fora das opções (ex.: motivo de cancelamento inexistente): 400, sem stack trace. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<DadosErro> tratarErroDeCorpoInvalido() {
        return ResponseEntity.badRequest()
                .body(new DadosErro("Corpo da requisição inválido ou com valor não permitido."));
    }

    public record DadosErroValidacao(
            String campo,
            String mensagem) {

        public DadosErroValidacao(FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }
}
