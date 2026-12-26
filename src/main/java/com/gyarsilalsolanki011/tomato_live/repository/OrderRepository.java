package com.gyarsilalsolanki011.tomato_live.repository;

import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Idempotency support

    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    // Customer orders

    List<Order> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);

    // Restaurant orders

    List<Order> findByRestaurant_IdOrderByCreatedAtDesc(Long restaurantId);

    // Rider orders

    List<Order> findByRider_IdOrderByCreatedAtDesc(Long riderId);

    // Orders by status

    List<Order> findByStatus(OrderStatus status);

    // Orders ready for dispatch

    List<Order> findByStatusOrderByCreatedAtAsc(OrderStatus status);

    // Lock order during dispatch or state transition

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o
        FROM Order o
        WHERE o.id = :orderId
    """)
    Optional<Order> findByIdForUpdate(
            @Param("orderId") Long orderId
    );

}
