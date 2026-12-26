package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(

        Long id,

        Long orderId,

        String transactionId,

        BigDecimal amount,

        PaymentStatus status,

        Instant createdAt

) {}
