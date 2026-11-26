package com.medassist.common.error;

import org.springframework.http.HttpStatus;

/** A requested resource does not exist (HTTP 404). */
public class NotFoundException extends BusinessException {

    public NotFoundException(String code, String message) {
        super(HttpStatus.NOT_FOUND, code, message);
    }

    public static NotFoundException of(String resource, Object id) {
        return new NotFoundException(ErrorCodes.NOT_FOUND, resource + " " + id + " was not found");
    }
}
