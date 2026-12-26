package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(

        Long id,

        Long customerId,

        Long restaurantId,

        Long riderId,

        BigDecimal total,

        OrderStatus status,

        Double pickupLatitude,

        Double pickupLongitude,

        Double deliveryLatitude,

        Double deliveryLongitude,

        Instant createdAt,

        Instant updatedAt

) {}
