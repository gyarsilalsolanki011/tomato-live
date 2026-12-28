package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import com.gyarsilalsolanki011.tomato_live.model.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateRiderRequest(

        @NotNull(message = "Vehicle type is required")
        VehicleType vehicleType,

        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than zero")
        Integer capacity

) {}
