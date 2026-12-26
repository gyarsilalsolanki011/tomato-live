package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import jakarta.validation.constraints.*;

public record PaymentRequest(

        @NotNull(message = "Order ID is required")
        @Positive
        Long orderId

) {}
