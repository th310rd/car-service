package com.uzcarshare.carservice.infrastructure.exception;

public record ErrorDetail(
        String field,
        String message
) {
}
