package org.example.bank.system.controller.GlobalExceptionHandler;

import org.example.bank.system.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SaldoInsuficienteException.class)
    public ResponseEntity<Map<String, String>> tratarSaldoInsuficiente(
            SaldoInsuficienteException excecao
    ){
        return ResponseEntity
                .unprocessableContent()
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ValorInvalidoException.class)
    public ResponseEntity<Map<String, String>> tratarValorInvalido(
            ValorInvalidoException excecao
    ){
        return ResponseEntity
                .unprocessableContent()
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ClienteDuplicadoException.class)
    public ResponseEntity<Map<String, String>> tratarClienteDuplicado(
            ClienteDuplicadoException excecao
    ){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ContaDuplicadaException.class)
    public ResponseEntity<Map<String, String>> tratarContaDuplicada(
            ContaDuplicadaException excecao
    ){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ClienteInvalidoException.class)
    public ResponseEntity<Map<String, String>> tratarClienteInvalido(
            ClienteInvalidoException excecao
    ){
        return ResponseEntity
                .unprocessableContent()
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(TransferenciaInvalidaException.class)
    public ResponseEntity<Map<String, String>> tratarTransferencia(
            TransferenciaInvalidaException excecao
    ){
        return ResponseEntity
                .unprocessableContent() // unprocessableContent() - Status 422
                .body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ContaInvalidaException.class)
    public ResponseEntity<Map<String, String>> tratarContaInvalida(
            ContaInvalidaException excecao
    ){
        return ResponseEntity
                .unprocessableContent()
                .body(Map.of("erro", excecao.getMessage()));
    }
}
