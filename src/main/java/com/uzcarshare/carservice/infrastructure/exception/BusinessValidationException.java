package com.uzcarshare.carservice.infrastructure.exception;

import java.util.List;

public class BusinessValidationException extends RuntimeException {

    private final List<ErrorDetail> errors;

    public BusinessValidationException(String message) {
        this(message, List.of());
    }

    public BusinessValidationException(String message, List<ErrorDetail> errors) {
        super(message);
        this.errors = errors;
    }

    public List<ErrorDetail> getErrors() {
        return errors;
    }
}
