package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.PaymentResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Payment;

public class PaymentMapper {

    private PaymentMapper() {
        // Utility class
    }

    public static PaymentResponse toResponse(Payment payment) {

        if (payment == null) {
            return null;
        }

        return new PaymentResponse(

                payment.getId(),

                payment.getOrder().getId(),

                payment.getTransactionId(),

                payment.getAmount(),

                payment.getStatus(),

                payment.getCreatedAt()
        );
    }

}
