package com.project.cardapplication.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String message,
        String path,
        String requestId,
        Map<String, String> fieldErrors
) {
}