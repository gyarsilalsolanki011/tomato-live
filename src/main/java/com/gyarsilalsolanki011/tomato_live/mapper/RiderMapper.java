package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.CreateRiderRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;

import java.util.List;

public class RiderMapper {

    private RiderMapper() {}

    public static Rider toEntity(CreateRiderRequest request, User user) {

        if (request == null) {
            return null;
        }

        return Rider.builder()
                .user(user)
                .vehicleType(request.vehicleType())
                .capacity(request.capacity())
                .activeOrders(0)
                .available(false)
                .build();
    }

    public static RiderResponse toResponse(Rider rider) {

        if (rider == null) {
            return null;
        }

        return new RiderResponse(
                rider.getId(),
                rider.getUser().getId(),
                rider.getUser().getName(),
                rider.getUser().getEmail(),
                rider.getVehicleType(),
                rider.getCapacity(),
                rider.getActiveOrders(),
                rider.isAvailable(),
                rider.getCapacity() - rider.getActiveOrders(),
                rider.getLastSeenAt()
        );
    }

    public static List<RiderResponse> toResponseList(List<Rider> riders) {

        return riders.stream()
                .map(RiderMapper::toResponse)
                .toList();
    }
}
