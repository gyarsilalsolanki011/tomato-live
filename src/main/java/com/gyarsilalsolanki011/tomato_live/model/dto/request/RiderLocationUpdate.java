package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

public record RiderLocationUpdate(
        @NotNull
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double latitude,

        @NotNull
        @DecimalMin("-180")
        @DecimalMax("180"
        ) Double longitude
) {}
