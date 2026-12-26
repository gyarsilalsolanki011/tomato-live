package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.VehicleType;

import java.time.Instant;

public record RiderResponse(

        Long id,

        Long userId,

        String name,

        VehicleType vehicleType,

        Integer capacity,

        Integer activeOrders,

        boolean available,

        Instant lastSeenAt

) {}
