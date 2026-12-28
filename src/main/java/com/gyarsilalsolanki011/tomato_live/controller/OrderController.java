package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.mapper.OrderMapper;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.CreateOrderRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.OrderResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;
import com.gyarsilalsolanki011.tomato_live.service.OrderService;
import com.gyarsilalsolanki011.tomato_live.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    // Create Order
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication authentication) {

        User customer = userService.getUserByEmail(
                authentication.getName()
        );

        // Build request using authenticated customer ID
        CreateOrderRequest orderRequest = new CreateOrderRequest(
                customer.getId(),
                request.restaurantId(),
                request.total(),
                request.pickupLatitude(),
                request.pickupLongitude(),
                request.deliveryLatitude(),
                request.deliveryLongitude()
        );

        Order order = orderService.createOrder(
                orderRequest,
                idempotencyKey
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(OrderMapper.toResponse(order));
    }

    // Get Order by ID
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long orderId) {

        Order order = orderService.getOrderById(orderId);

        return ResponseEntity.ok(
                OrderMapper.toResponse(order)
        );
    }

    // Get Customer Orders
    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Authentication authentication) {

        User customer = userService.getUserByEmail(
                authentication.getName()
        );

        List<Order> orders = orderService.getOrdersByCustomer(
                customer.getId()
        );

        return ResponseEntity.ok(
                OrderMapper.toResponseList(orders)
        );
    }

    // Get Restaurant Orders
    @GetMapping("/restaurant/my-orders")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<List<OrderResponse>> getRestaurantOrders(
            Authentication authentication) {

        User restaurant = userService.getUserByEmail(
                authentication.getName()
        );

        List<Order> orders = orderService.getOrdersByRestaurant(
                restaurant.getId()
        );

        return ResponseEntity.ok(
                OrderMapper.toResponseList(orders)
        );
    }

    // Update Order Status
    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasRole('RESTAURANT') or hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        Order order = orderService.updateOrderStatus(
                orderId,
                status
        );

        return ResponseEntity.ok(
                OrderMapper.toResponse(order)
        );
    }

    // Cancel Order
    @PatchMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long orderId) {

        Order order = orderService.cancelOrder(orderId);

        return ResponseEntity.ok(
                OrderMapper.toResponse(order)
        );
    }
}
