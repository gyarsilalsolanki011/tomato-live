package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;

import java.time.Instant;

public record TrackingResponse(

        Long orderId,

        OrderStatus status,

        Long riderId,

        String riderName,

        Double latitude,

        Double longitude,

        Double etaMinutes,

        Instant lastUpdatedAt

) {}
