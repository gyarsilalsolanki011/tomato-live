package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;

public class RiderMapper {

    private RiderMapper() {
        // Utility class
    }

    public static RiderResponse toResponse(Rider rider) {

        if (rider == null) {
            return null;
        }

        return new RiderResponse(

                rider.getId(),

                rider.getUser().getId(),

                rider.getUser().getName(),

                rider.getVehicleType(),

                rider.getCapacity(),

                rider.getActiveOrders(),

                rider.isAvailable(),

                rider.getLastSeenAt()
        );
    }

}
