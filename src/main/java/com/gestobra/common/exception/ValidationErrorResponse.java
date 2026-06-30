package com.gestobra.common.exception;

public record ValidationErrorResponse(
        String field,
        String message,
        Object rejectedValue
) {
}
