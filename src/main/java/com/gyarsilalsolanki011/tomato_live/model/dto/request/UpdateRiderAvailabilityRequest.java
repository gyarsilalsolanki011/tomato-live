package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateRiderAvailabilityRequest(

        @NotNull(message = "Availability status is required")
        Boolean available

) {}
