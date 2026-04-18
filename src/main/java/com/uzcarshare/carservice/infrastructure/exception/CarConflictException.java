package com.uzcarshare.carservice.infrastructure.exception;

public class CarConflictException extends RuntimeException {

    public CarConflictException(String message) {
        super(message);
    }
}
