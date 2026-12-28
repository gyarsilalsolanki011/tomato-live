package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.DispatchOfferResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;

import java.util.List;

public class DispatchOfferMapper {

    private DispatchOfferMapper() {}

    public static DispatchOfferResponse toResponse(
            DispatchOffer offer
    ) {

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

    public static List<DispatchOfferResponse> toResponseList(
            List<DispatchOffer> offers
    ) {

        return offers.stream()
                .map(DispatchOfferMapper::toResponse)
                .toList();
    }
}