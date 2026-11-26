package com.medassist.common.error;

/**
 * One invalid input value, reported in the {@code errors} array of a {@code VALIDATION_FAILED} problem.
 *
 * @param field   request field path, e.g. {@code lines[0].quantityUnits}
 * @param message human-readable message suitable for showing next to the field
 */
public record FieldErrorDetail(String field, String message) {
}
