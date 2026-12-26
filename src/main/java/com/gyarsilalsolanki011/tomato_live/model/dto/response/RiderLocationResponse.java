package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import java.time.Instant;

public record RiderLocationResponse(

        Long riderId,

        Double latitude,

        Double longitude,

        Instant updatedAt,

        boolean online

) {}
