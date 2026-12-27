package com.facundorios.wallet.api.exception;

import java.time.Instant;

public record ErrorResponse(
        int status,
        String error,
        Object message,
        Instant timestamp
) {
    public static ErrorResponse of (int status, String error, String message) {
        return new ErrorResponse(status,error,message, Instant.now());


}}
