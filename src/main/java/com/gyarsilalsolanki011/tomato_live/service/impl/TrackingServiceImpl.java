package com.gyarsilalsolanki011.tomato_live.service.impl;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderLocationResponse;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.TrackingResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;
import com.gyarsilalsolanki011.tomato_live.repository.OrderRepository;
import com.gyarsilalsolanki011.tomato_live.service.RiderLocationService;
import com.gyarsilalsolanki011.tomato_live.service.TrackingService;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingServiceImpl implements TrackingService {

    private final OrderRepository orderRepository;
    private final RiderLocationService riderLocationService;

    // Multiple customers can subscribe to the same order.
    private final ConcurrentHashMap<Long, Set<SseEmitter>> emitters =
            new ConcurrentHashMap<>();

    private static final long SSE_TIMEOUT = 30 * 60 * 1000L;

    // Assumed average delivery speed: 25 km/hour.
    private static final double AVERAGE_SPEED_KMPH = 25.0;

    // ------------------------------------------------
    // GET ORDER TRACKING
    // ------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getOrderTracking(Long orderId) {

        Order order = getOrder(orderId);

        Rider rider = order.getRider();

        Long riderId = null;
        Double latitude = null;
        Double longitude = null;
        Double eta = null;
        Instant lastUpdatedAt = null;

        if (rider != null) {

            riderId = rider.getId();

            if (riderLocationService.isRiderOnline(riderId)) {

                RiderLocationResponse location =
                        riderLocationService.getRiderLocation(riderId);

                latitude = location.latitude();
                longitude = location.longitude();
                lastUpdatedAt = location.updatedAt();

                eta = calculateETA(order, location);
            }
        }

        return new TrackingResponse(
                order.getId(),
                order.getStatus(),
                riderId,
                rider != null ? rider.getUser().getName() : null,
                latitude,
                longitude,
                eta,
                lastUpdatedAt
        );
    }

    // ------------------------------------------------
    // SUBSCRIBE TO ORDER TRACKING
    // ------------------------------------------------

    @Override
    public SseEmitter subscribeToOrderTracking(Long orderId) {

        // Validate that the order exists.
        getOrder(orderId);

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        emitters.computeIfAbsent(
                orderId,
                key -> ConcurrentHashMap.newKeySet()
        ).add(emitter);

        emitter.onCompletion(() -> removeEmitter(orderId, emitter));

        emitter.onTimeout(() -> {
            emitter.complete();
            removeEmitter(orderId, emitter);
        });

        emitter.onError(error ->
                removeEmitter(orderId, emitter)
        );

        // Send initial tracking information.
        try {

            emitter.send(
                    SseEmitter.event()
                            .name("tracking")
                            .data(getOrderTracking(orderId))
            );

        } catch (IOException | RuntimeException exception) {

            removeEmitter(orderId, emitter);
            emitter.completeWithError(exception);

        }

        return emitter;
    }

    // ------------------------------------------------
    // PUBLISH TRACKING UPDATE
    // ------------------------------------------------

    @Override
    public void publishTrackingUpdate(Long orderId) {

        Set<SseEmitter> orderEmitters = emitters.get(orderId);

        if (orderEmitters == null || orderEmitters.isEmpty()) {
            return;
        }

        TrackingResponse response;

        try {
            response = getOrderTracking(orderId);
        } catch (RuntimeException exception) {
            log.error("Unable to fetch tracking information for order {}",
                    orderId, exception);
            return;
        }

        for (SseEmitter emitter : orderEmitters) {

            try {

                emitter.send(
                        SseEmitter.event()
                                .name("tracking")
                                .data(response)
                );

            } catch (IOException | RuntimeException exception) {

                emitter.completeWithError(exception);
                removeEmitter(orderId, emitter);

            }
        }

        // Close subscriptions when the order reaches a terminal state.
        switch (response.status()) {
            case DELIVERED, CANCELLED -> completeOrderEmitters(orderId);
            default -> {
            }
        }
    }

    // ------------------------------------------------
    // CALCULATE ETA
    // ------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Double calculateETA(Long orderId) {

        Order order = getOrder(orderId);

        Rider rider = order.getRider();

        if (rider == null ||
                !riderLocationService.isRiderOnline(rider.getId())) {
            return null;
        }

        RiderLocationResponse location =
                riderLocationService.getRiderLocation(rider.getId());

        return calculateETA(order, location);
    }

    // ------------------------------------------------
    // INTERNAL ETA CALCULATION
    // ------------------------------------------------

    private Double calculateETA(
            Order order,
            RiderLocationResponse location) {

        Double deliveryLatitude = order.getDeliveryLatitude();
        Double deliveryLongitude = order.getDeliveryLongitude();

        if (deliveryLatitude == null || deliveryLongitude == null) {
            return null;
        }

        double distance = calculateDistance(
                location.latitude(),
                location.longitude(),
                deliveryLatitude,
                deliveryLongitude
        );

        double eta = (distance / AVERAGE_SPEED_KMPH) * 60;

        // Add a small handling buffer.
        return Math.ceil(eta + 3);
    }

    // ------------------------------------------------
    // HAVERSINE DISTANCE
    // ------------------------------------------------

    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final double EARTH_RADIUS_KM = 6371.0;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                        +
                        Math.cos(Math.toRadians(lat1))
                                * Math.cos(Math.toRadians(lat2))
                                * Math.sin(lonDistance / 2)
                                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS_KM * c;
    }

    // ------------------------------------------------
    // GET ORDER
    // ------------------------------------------------

    private Order getOrder(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Order not found: " + orderId
                        )
                );
    }

    // ------------------------------------------------
    // REMOVE EMITTER
    // ------------------------------------------------

    private void removeEmitter(
            Long orderId,
            SseEmitter emitter) {

        Set<SseEmitter> orderEmitters = emitters.get(orderId);

        if (orderEmitters != null) {

            orderEmitters.remove(emitter);

            if (orderEmitters.isEmpty()) {
                emitters.remove(orderId, orderEmitters);
            }
        }
    }

    // ------------------------------------------------
    // COMPLETE ORDER EMITTERS
    // ------------------------------------------------

    private void completeOrderEmitters(Long orderId) {

        Set<SseEmitter> orderEmitters = emitters.remove(orderId);

        if (orderEmitters != null) {

            orderEmitters.forEach(SseEmitter::complete);
        }
    }
}
