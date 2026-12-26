package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.CreateOrderRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    Order createOrder(
            CreateOrderRequest request,
            String idempotencyKey
    );

    Order getOrderById(Long orderId);

    List<Order> getOrdersByCustomer(Long customerId);

    List<Order> getOrdersByRestaurant(Long restaurantId);

    Order updateOrderStatus(
            Long orderId,
            OrderStatus newStatus
    );

    Order cancelOrder(Long orderId);

}
