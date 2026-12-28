package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.CreateOrderRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;
import com.gyarsilalsolanki011.tomato_live.repository.OrderRepository;
import com.gyarsilalsolanki011.tomato_live.repository.UserRepository;
import com.gyarsilalsolanki011.tomato_live.service.OrderService;

import com.gyarsilalsolanki011.tomato_live.exception.ResourceNotFoundException;
import com.gyarsilalsolanki011.tomato_live.exception.BadRequestException;
import com.gyarsilalsolanki011.tomato_live.exception.InvalidOrderStateException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // Create Order
    @Override
    public Order createOrder(
            CreateOrderRequest request,
            String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BadRequestException(
                    "Idempotency key is required"
            );
        }

        // Check duplicate request
        if (orderRepository.existsByIdempotencyKey(idempotencyKey)) {
            return orderRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Order not found for idempotency key"
                            )
                    );
        }

        // Validate customer
        User customer = userRepository.findById(request.customerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"
                        )
                );

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new BadRequestException(
                    "Invalid customer account"
            );
        }

        if (!customer.isEnabled()) {
            throw new BadRequestException(
                    "Customer account is disabled"
            );
        }

        // Validate restaurant
        User restaurant = userRepository.findById(request.restaurantId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found"
                        )
                );

        if (restaurant.getRole() != UserRole.RESTAURANT) {
            throw new BadRequestException(
                    "Invalid restaurant account"
            );
        }

        if (!restaurant.isEnabled()) {
            throw new BadRequestException(
                    "Restaurant account is disabled"
            );
        }

        if (request.total() == null ||
                request.total().signum() <= 0) {
            throw new BadRequestException(
                    "Order total must be greater than zero"
            );
        }

        // Create Order
        Order order = new Order();

        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setTotal(request.total());

        order.setPickupLatitude(request.pickupLatitude());
        order.setPickupLongitude(request.pickupLongitude());

        order.setDeliveryLatitude(request.deliveryLatitude());
        order.setDeliveryLongitude(request.deliveryLongitude());

        order.setIdempotencyKey(idempotencyKey);

        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        return orderRepository.save(order);
    }

    // Get Order by ID
    @Override
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId
                        )
                );
    }

    // Get Orders by Customer
    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomer(Long customerId) {

        return orderRepository
                .findByCustomer_IdOrderByCreatedAtDesc(customerId);
    }

    // Get Orders by Restaurant
    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByRestaurant(Long restaurantId) {

        return orderRepository
                .findByRestaurant_IdOrderByCreatedAtDesc(restaurantId);
    }

    // Update Order Status
    @Override
    public Order updateOrderStatus(
            Long orderId,
            OrderStatus newStatus) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId
                        )
                );

        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());

        return orderRepository.save(order);
    }

    // Cancel Order
    @Override
    public Order cancelOrder(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId
                        )
                );

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new InvalidOrderStateException(
                    "Only placed orders can be cancelled"
            );
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(Instant.now());

        return orderRepository.save(order);
    }

    // Validate Order Status Transitions
    private void validateStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        if (newStatus == null) {
            throw new BadRequestException(
                    "New order status is required"
            );
        }

        boolean validTransition = switch (currentStatus) {

            case PLACED ->
                    newStatus == OrderStatus.ACCEPTED ||
                            newStatus == OrderStatus.CANCELLED;

            case ACCEPTED ->
                    newStatus == OrderStatus.READY;

            case READY ->
                    newStatus == OrderStatus.PICKED_UP;

            case PICKED_UP ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new InvalidOrderStateException(
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus
            );
        }
    }
}
