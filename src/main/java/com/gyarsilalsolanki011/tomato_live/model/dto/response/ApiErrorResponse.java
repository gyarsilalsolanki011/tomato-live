package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(

        Instant timestamp,

        int status,

        String error,

        String message,

        String path,

        Map<String, String> validationErrors

) {}
