package com.medassist.common.error;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Translates every exception leaving a controller into the standard problem response.
 * <p>
 * Framework exceptions (unsupported method, malformed JSON, ...) are handled by
 * {@link ResponseEntityExceptionHandler} and enriched in {@link #handleExceptionInternal}.
 * Messages from unexpected exceptions are never exposed to clients.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex) {
        log.debug("Business exception: {} - {}", ex.getCode(), ex.getMessage());
        return respond(ProblemDetails.of(ex.getStatus(), ex.getCode(), ex.getMessage()));
    }

    /** Bean Validation failures on {@code @Validated} service or component methods. */
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ProblemDetail> handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldErrorDetail> errors = ex.getConstraintViolations().stream()
                .map(v -> new FieldErrorDetail(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return respond(ProblemDetails.validation("Request validation failed", errors));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ResponseEntity<ProblemDetail> handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        log.debug("Optimistic lock conflict", ex);
        return respond(ProblemDetails.of(HttpStatus.CONFLICT, ErrorCodes.OPTIMISTIC_LOCK_CONFLICT,
                "The record was changed by someone else. Reload it and try again."));
    }

    /**
     * Last-line-of-defence database constraints. The SQL message is logged, never returned,
     * because it can reveal schema details.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return respond(ProblemDetails.of(HttpStatus.CONFLICT, ErrorCodes.DATA_INTEGRITY_VIOLATION,
                "The request conflicts with existing data."));
    }

    /**
     * Security exceptions are re-thrown so Spring Security's {@code ExceptionTranslationFilter}
     * produces the correct 401/403 response instead of the generic 500 handler below.
     */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    void rethrowSecurityException(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return respond(ProblemDetails.of(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodes.INTERNAL_ERROR,
                "An unexpected error occurred. Quote the traceId when reporting this problem."));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldErrorDetail> errors = new ArrayList<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.add(new FieldErrorDetail(fe.getField(), messageOf(fe))));
        ex.getBindingResult().getGlobalErrors()
                .forEach(ge -> errors.add(new FieldErrorDetail(ge.getObjectName(), messageOf(ge))));
        return handleExceptionInternal(ex, ProblemDetails.validation("Request validation failed", errors),
                headers, HttpStatus.BAD_REQUEST, request);
    }

    /** Validation of {@code @RequestParam}, {@code @PathVariable} and other method parameters. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldErrorDetail> errors = new ArrayList<>();
        ex.getParameterValidationResults().forEach(result -> {
            String name = result.getMethodParameter().getParameterName();
            result.getResolvableErrors().forEach(error -> errors.add(new FieldErrorDetail(
                    error instanceof FieldError fe ? fe.getField() : name, messageOf(error))));
        });
        return handleExceptionInternal(ex, ProblemDetails.validation("Request validation failed", errors),
                headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetails.of(HttpStatus.BAD_REQUEST, ErrorCodes.MALFORMED_REQUEST,
                "The request body is missing or is not valid JSON for this endpoint.");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Ensures framework-generated problems also carry {@code code} and {@code traceId}.
     * <p>
     * Most built-in handlers (405, 406, 415, ...) pass a {@code null} body and let the superclass
     * build it from the {@link ErrorResponse}; the body is built here first so it can be enriched.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        if (body == null && ex instanceof ErrorResponse errorResponse) {
            body = errorResponse.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
        }
        if (body instanceof ProblemDetail problem) {
            ProblemDetails.enrich(problem, ErrorCodes.forStatus(statusCode.value()));
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    private static ResponseEntity<ProblemDetail> respond(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    private static String messageOf(MessageSourceResolvable error) {
        return error.getDefaultMessage() != null ? error.getDefaultMessage() : "is invalid";
    }
}
