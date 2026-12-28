package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;

import java.util.List;

public interface DispatchOfferService {

    void dispatchOrder(Long orderId);

    DispatchOffer createOffer(
            Long orderId,
            Long riderId
    );

    DispatchOffer acceptOffer(
            Long riderId,
            Long offerId
    );

    DispatchOffer rejectOffer(
            Long riderId,
            Long offerId
    );

    List<DispatchOffer> getRiderOffers(Long riderId);

    void expireOffers();

    void retryDispatch(Long orderId);

}
