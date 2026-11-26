package com.medassist.common.error;

import org.springframework.http.HttpStatus;

/**
 * The request is well-formed but breaks a business rule, e.g. selling an expired batch or
 * paying more than the outstanding amount (HTTP 422).
 */
public class BusinessRuleViolationException extends BusinessException {

    public BusinessRuleViolationException(String code, String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, code, message);
    }
}
