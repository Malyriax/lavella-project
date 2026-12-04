package com.lavella.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String name, Object id) {
        super(name + " invalid request for: " + id);
    }
}

