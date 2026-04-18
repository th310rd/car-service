package com.uzcarshare.carservice.infrastructure.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return buildProblemDetail(HttpStatus.NOT_FOUND, "Resource not found", "RESOURCE_NOT_FOUND", exception.getMessage(), List.of(), request);
    }

    @ExceptionHandler(CarConflictException.class)
    public ProblemDetail handleCarConflict(CarConflictException exception, HttpServletRequest request) {
        return buildProblemDetail(HttpStatus.CONFLICT, "Car conflict", "CAR_CONFLICT", exception.getMessage(), List.of(), request);
    }

    @ExceptionHandler(BusinessValidationException.class)
    public ProblemDetail handleBusinessValidation(BusinessValidationException exception, HttpServletRequest request) {
        return buildProblemDetail(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Business validation failed",
                "BUSINESS_VALIDATION_ERROR",
                exception.getMessage(),
                exception.getErrors(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<ErrorDetail> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> new ErrorDetail(fieldError.getField(), fieldError.getDefaultMessage()))
                .toList();
        return buildProblemDetail(HttpStatus.BAD_REQUEST, "Validation failed", "VALIDATION_ERROR", "Request validation failed.", errors, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException exception, HttpServletRequest request) {
        List<ErrorDetail> errors = exception.getConstraintViolations().stream()
                .map(violation -> new ErrorDetail(violation.getPropertyPath().toString(), violation.getMessage()))
                .toList();
        return buildProblemDetail(HttpStatus.BAD_REQUEST, "Validation failed", "VALIDATION_ERROR", "Request validation failed.", errors, request);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException exception, HttpServletRequest request) {
        return buildProblemDetail(
                HttpStatus.CONFLICT,
                "Optimistic lock conflict",
                "OPTIMISTIC_LOCK_CONFLICT",
                "The resource was modified by another transaction. Please retry.",
                List.of(),
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception, HttpServletRequest request) {
        return buildProblemDetail(
                HttpStatus.CONFLICT,
                "Data conflict",
                "DATA_CONFLICT",
                "The request could not be completed because of a persisted data conflict.",
                List.of(),
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception exception, HttpServletRequest request) {
        return buildProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred.",
                List.of(),
                request
        );
    }

    private ProblemDetail buildProblemDetail(
            HttpStatus status,
            String title,
            String code,
            String detail,
            List<ErrorDetail> errors,
            HttpServletRequest request
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        problemDetail.setType(URI.create("https://uzcarshare/errors/" + code.toLowerCase().replace('_', '-')));
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("code", code);
        problemDetail.setProperty("traceId", MDC.get("traceId"));
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }
}
