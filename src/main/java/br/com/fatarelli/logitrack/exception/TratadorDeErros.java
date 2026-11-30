package br.com.fatarelli.logitrack.exception;

import br.com.fatarelli.logitrack.carga.CargaNaoEncontradaException;
import br.com.fatarelli.logitrack.carga.RegraNegocioException;
import br.com.fatarelli.logitrack.carga.TransicaoInvalidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(CargaNaoEncontradaException.class)
    public ResponseEntity<ErroResponse> naoEncontrada(CargaNaoEncontradaException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler({TransicaoInvalidaException.class, RegraNegocioException.class})
    public ResponseEntity<ErroResponse> regraDeNegocio(RuntimeException ex) {
        return resposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroResponse> loginInvalido(AuthenticationException ex) {
        return resposta(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.put(erro.getField(), erro.getDefaultMessage()));
        return resposta(HttpStatus.BAD_REQUEST, "Tem campo inválido na requisição", campos);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErroResponse> formatoInvalido(Exception ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Formato inválido. Confira datas (aaaa-mm-dd) e os valores de status", null);
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String mensagem, Map<String, String> campos) {
        return ResponseEntity.status(status).body(new ErroResponse(status.value(), mensagem, campos));
    }
}
