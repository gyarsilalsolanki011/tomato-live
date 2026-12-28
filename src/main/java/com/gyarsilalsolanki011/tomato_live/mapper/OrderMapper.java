package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.OrderResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;

import java.util.List;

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
                order.getCustomer().getName(),

                order.getRestaurant().getId(),
                order.getRestaurant().getName(),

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

    // Convert list of orders to list of responses
    public static List<OrderResponse> toResponseList(List<Order> orders) {

        return orders.stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

}
