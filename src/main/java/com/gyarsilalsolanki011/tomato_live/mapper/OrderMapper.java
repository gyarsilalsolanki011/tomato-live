package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.OrderResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;

public class OrderMapper {

    private OrderMapper() {
        // Utility class
    }

    public static OrderResponse toResponse(Order order) {

        if (order == null) {
            return null;
        }

        return new OrderResponse(

                order.getId(),

                order.getCustomer().getId(),

                order.getRestaurant().getId(),

                order.getRider() != null
                        ? order.getRider().getId()
                        : null,

                order.getTotal(),

                order.getStatus(),

                order.getPickupLatitude(),

                order.getPickupLongitude(),

                order.getDeliveryLatitude(),

                order.getDeliveryLongitude(),

                order.getCreatedAt(),

                order.getUpdatedAt()
        );
    }

}
