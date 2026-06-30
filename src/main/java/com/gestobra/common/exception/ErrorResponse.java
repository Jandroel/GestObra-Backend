package com.gestobra.common.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        String traceId,
        List<ValidationErrorResponse> validationErrors
) {
}
