package com.gestobra.common.response;

import com.gestobra.common.util.TraceIdUtil;

import java.time.LocalDateTime;

public record ApiResponse<T>(
        LocalDateTime timestamp,
        int status,
        String message,
        T data,
        String traceId
) {
    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(LocalDateTime.now(), status, message, data, TraceIdUtil.currentTraceId());
    }
}
