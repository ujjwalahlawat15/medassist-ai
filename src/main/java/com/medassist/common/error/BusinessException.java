package com.medassist.common.error;

import org.springframework.http.HttpStatus;

/**
 * Base type for expected, client-facing failures raised by application services.
 * <p>
 * Each instance carries a stable machine-readable {@code code} (e.g. {@code BATCH_EXPIRED}) that the
 * frontend maps to UX, and the HTTP status returned to the client. The message becomes the
 * problem {@code detail} and must therefore be safe to show to users (no internal identifiers,
 * SQL, or stack information).
 */
public class BusinessException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    public BusinessException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
