package com.urlshortener.url_shortener.exception;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // aplica-se a todos os Controllers
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // O formato único de todas as respostas de erro
    public record ErrorResponse(int status, String error, Map<String, List<String>> details) {}

    // Falha das regras do DTO (@NotBlank, @Pattern, @Size)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, List<String>> details = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
            // agrupa por campo: um campo pode falhar mais do que uma regra
            details.computeIfAbsent(fe.getField(), k -> new ArrayList<>())
                   .add(fe.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Pedido inválido", details);
    }

    // JSON estragado ou ilegível
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Corpo do pedido inválido", Map.of());
    }

    // Código curto que não existe
    @ExceptionHandler(ShortUrlNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ShortUrlNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Código não encontrado", Map.of());
    }

    // Não foi possível gerar um código único
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        log.error("Erro interno", ex); // o detalhe real vai só para o log
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                     "Erro interno. Tenta novamente mais tarde.", Map.of());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error,
                                                Map<String, List<String>> details) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), error, details));
    }
}