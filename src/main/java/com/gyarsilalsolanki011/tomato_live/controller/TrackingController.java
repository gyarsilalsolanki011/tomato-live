package com.gyarsilalsolanki011.tomato_live.controller;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.TrackingResponse;
import com.gyarsilalsolanki011.tomato_live.service.TrackingService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    // Get current order tracking
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<TrackingResponse> getOrderTracking(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                trackingService.getOrderTracking(orderId)
        );
    }

    // Subscribe to real-time order tracking
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping(
            value = "/orders/{orderId}/subscribe",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter subscribeToOrderTracking(
            @PathVariable Long orderId) {

        return trackingService.subscribeToOrderTracking(orderId);
    }

    // Get estimated delivery time
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/orders/{orderId}/eta")
    public ResponseEntity<Double> calculateETA(
            @PathVariable Long orderId) {

        Double eta = trackingService.calculateETA(orderId);

        if (eta == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(eta);
    }
}
