package com.medassist.common.error;

import java.util.List;

import com.medassist.common.web.CorrelationIdFilter;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/**
 * Builds the standard MedAssist error body: an RFC 9457 {@link ProblemDetail} extended with
 * {@code code}, {@code traceId} and (for validation failures) {@code errors}.
 */
public final class ProblemDetails {

    public static final String CODE = "code";
    public static final String TRACE_ID = "traceId";
    public static final String ERRORS = "errors";

    private ProblemDetails() {
    }

    public static ProblemDetail of(HttpStatusCode status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        return enrich(problem, code);
    }

    public static ProblemDetail validation(String detail, List<FieldErrorDetail> errors) {
        ProblemDetail problem = of(HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_FAILED, detail);
        problem.setProperty(ERRORS, errors);
        return problem;
    }

    /**
     * Adds {@code code} (unless one is already present) and the current request's {@code traceId}.
     */
    public static ProblemDetail enrich(ProblemDetail problem, String code) {
        if (problem.getProperties() == null || !problem.getProperties().containsKey(CODE)) {
            problem.setProperty(CODE, code);
        }
        String traceId = CorrelationIdFilter.currentCorrelationId();
        if (traceId != null) {
            problem.setProperty(TRACE_ID, traceId);
        }
        return problem;
    }
}
