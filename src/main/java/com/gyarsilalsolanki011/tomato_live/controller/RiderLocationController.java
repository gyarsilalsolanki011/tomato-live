package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.RiderLocationUpdate;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderLocationResponse;
import com.gyarsilalsolanki011.tomato_live.service.RiderLocationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riders/location")
@RequiredArgsConstructor
public class RiderLocationController {

    private final RiderLocationService riderLocationService;

    // Only riders can update their location
    @PreAuthorize("hasRole('RIDER')")
    @PutMapping("/{riderId}")
    public ResponseEntity<Void> updateLocation(
            @PathVariable Long riderId,
            @Valid @RequestBody RiderLocationUpdate request) {

        riderLocationService.updateLocation(riderId, request);
        return ResponseEntity.ok().build();
    }

    // Authorized users can view rider location
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'RIDER')")
    @GetMapping("/{riderId}")
    public ResponseEntity<RiderLocationResponse> getRiderLocation(
            @PathVariable Long riderId) {

        return ResponseEntity.ok(
                riderLocationService.getRiderLocation(riderId)
        );
    }

    // Only admin and dispatch-related roles can search nearby riders
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    @GetMapping("/nearby")
    public ResponseEntity<List<Long>> findNearbyRiders(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5.0") Double radiusInKm) {

        return ResponseEntity.ok(
                riderLocationService.findNearbyRiders(
                        latitude, longitude, radiusInKm
                )
        );
    }

    @PreAuthorize("hasAnyRole('RIDER', 'ADMIN')")
    @GetMapping("/{riderId}/online")
    public ResponseEntity<Boolean> isRiderOnline(
            @PathVariable Long riderId) {

        return ResponseEntity.ok(
                riderLocationService.isRiderOnline(riderId)
        );
    }

    @PreAuthorize("hasAnyRole('RIDER', 'ADMIN')")
    @DeleteMapping("/{riderId}")
    public ResponseEntity<Void> removeRiderLocation(
            @PathVariable Long riderId) {

        riderLocationService.removeRiderLocation(riderId);
        return ResponseEntity.noContent().build();
    }
}