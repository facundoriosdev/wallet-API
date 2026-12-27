package com.facundorios.wallet.api.exception;


import jakarta.persistence.OptimisticLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation (MethodArgumentNotValidException ex){
        String msj = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request payload");

        return ResponseEntity.badRequest().body(ErrorResponse.of(400,"Bad Request",msj));
    }
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingHeader (MissingRequestHeaderException ex){
        return ResponseEntity.badRequest().body(ErrorResponse.of(
                400,"bad request","Missing required header" + ex.getMessage()));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule (IllegalArgumentException ex){
        return ResponseEntity.badRequest().body(ErrorResponse.of(
                400,"bad request",ex.getMessage()));
    }
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public  ResponseEntity<ErrorResponse> handleOptimisticLockingFailure (OptimisticLockingFailureException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(
                409,"Conflict","Concurrent modification detected. Please retry the operation."));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation (DataIntegrityViolationException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(
                409,"Conflict","Data integrity violation"));
    }


}
