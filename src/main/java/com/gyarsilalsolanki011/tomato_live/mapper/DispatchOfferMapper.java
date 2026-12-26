package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.DispatchOfferResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;

public class DispatchOfferMapper {

    private DispatchOfferMapper() {
        // Utility class
    }

    public static DispatchOfferResponse toResponse(
            DispatchOffer offer) {

        if (offer == null) {
            return null;
        }

        return new DispatchOfferResponse(

                offer.getId(),

                offer.getOrder().getId(),

                offer.getRider().getId(),

                offer.getStatus(),

                offer.getExpiresAt(),

                offer.getCreatedAt()
        );
    }

}
