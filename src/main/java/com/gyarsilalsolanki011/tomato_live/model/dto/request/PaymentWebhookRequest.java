package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PaymentWebhookRequest(

        @NotBlank(message = "Event ID is required")
        String id,

        @NotBlank(message = "Event type is required")
        String type,

        @NotNull(message = "Event data is required")
        PaymentWebhookData data

) {

    public record PaymentWebhookData(

            @NotNull
            @Positive
            Long order_id,

            @NotNull
            @DecimalMin("0.01")
            BigDecimal amount

    ) {}

}
