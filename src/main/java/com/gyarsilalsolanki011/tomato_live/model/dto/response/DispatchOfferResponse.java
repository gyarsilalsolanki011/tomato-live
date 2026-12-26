package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.DispatchOfferStatus;

import java.time.Instant;

public record DispatchOfferResponse(

        Long offerId,

        Long orderId,

        Long riderId,

        DispatchOfferStatus status,

        Instant expiresAt,

        Instant createdAt

) {}
