package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;

import java.util.List;

public interface RiderService {

    Rider createRider(Rider rider);

    Rider getRiderById(Long riderId);

    Rider getRiderByUserId(Long userId);

    Rider updateRider(Long riderId, Rider rider);

    Rider updateAvailability(
            Long riderId,
            boolean available
    );

    boolean isRiderEligible(Long riderId);

    List<Rider> getAvailableRiders();

}
