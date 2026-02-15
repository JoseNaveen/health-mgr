package com.example.health.domain.exception;

public class MissingUserContextException extends RuntimeException {
    public MissingUserContextException(String message) {
        super(message);
    }
}
