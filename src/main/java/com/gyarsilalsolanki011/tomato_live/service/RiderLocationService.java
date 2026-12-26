package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.RiderLocationUpdate;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderLocationResponse;

import java.util.List;

public interface RiderLocationService {

    void updateLocation(
            Long riderId,
            RiderLocationUpdate request
    );

    RiderLocationResponse getRiderLocation(Long riderId);

    List<Long> findNearbyRiders(
            Double latitude,
            Double longitude,
            Double radiusInKm
    );

    boolean isRiderOnline(Long riderId);

    void removeRiderLocation(Long riderId);

}
