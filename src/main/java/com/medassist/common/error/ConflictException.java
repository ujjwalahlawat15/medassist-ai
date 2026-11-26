package com.medassist.common.error;

import org.springframework.http.HttpStatus;

/** The request conflicts with current state: duplicates, illegal status transitions (HTTP 409). */
public class ConflictException extends BusinessException {

    public ConflictException(String code, String message) {
        super(HttpStatus.CONFLICT, code, message);
    }
}
