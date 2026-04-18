package com.uzcarshare.carservice.api.response;

import java.util.Map;
import org.slf4j.MDC;

public record ApiResponse<T>(
        T data,
        Map<String, Object> meta,
        String traceId
) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, Map.of(), MDC.get("traceId"));
    }
}
