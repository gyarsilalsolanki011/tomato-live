package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.mapper.RiderMapper;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.CreateRiderRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;
import com.gyarsilalsolanki011.tomato_live.service.RiderService;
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
@RequestMapping("/api/riders")
@RequiredArgsConstructor
public class RiderController {

    private final RiderService riderService;
    private final UserService userService;

    // 1. Create Rider Profile
    @PostMapping
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RiderResponse> createRider(
            @Valid @RequestBody CreateRiderRequest request,
            Authentication authentication) {

        var user = userService.getUserByEmail(authentication.getName());

        Rider rider = RiderMapper.toEntity(request, user);

        Rider savedRider = riderService.createRider(rider);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RiderMapper.toResponse(savedRider));
    }

    // 2. Get Rider By ID
    @GetMapping("/{riderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RIDER')")
    public ResponseEntity<RiderResponse> getRiderById(
            @PathVariable Long riderId) {

        Rider rider = riderService.getRiderById(riderId);

        return ResponseEntity.ok(RiderMapper.toResponse(rider));
    }

    // 3. Get Current Rider Profile
    @GetMapping("/me")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RiderResponse> getMyRiderProfile(
            Authentication authentication) {

        var user = userService.getUserByEmail(authentication.getName());

        Rider rider = riderService.getRiderByUserId(user.getId());

        return ResponseEntity.ok(RiderMapper.toResponse(rider));
    }

    // 4. Update Rider Profile
    @PutMapping("/{riderId}")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RiderResponse> updateRider(
            @PathVariable Long riderId,
            @Valid @RequestBody CreateRiderRequest request,
            Authentication authentication) {

        var user = userService.getUserByEmail(authentication.getName());

        Rider existingRider = riderService.getRiderById(riderId);

        if (!existingRider.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to update this rider profile"
            );
        }

        Rider updatedRider = RiderMapper.toEntity(request, user);

        Rider rider = riderService.updateRider(riderId, updatedRider);

        return ResponseEntity.ok(RiderMapper.toResponse(rider));
    }

    // 5. Update Rider Availability
    @PatchMapping("/{riderId}/availability")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RiderResponse> updateAvailability(
            @PathVariable Long riderId,
            @RequestParam boolean available,
            Authentication authentication) {

        var user = userService.getUserByEmail(authentication.getName());

        Rider existingRider = riderService.getRiderById(riderId);

        if (!existingRider.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to update this rider availability"
            );
        }

        Rider rider = riderService.updateAvailability(riderId, available);

        return ResponseEntity.ok(RiderMapper.toResponse(rider));
    }

    // 6. Check Rider Eligibility
    @GetMapping("/{riderId}/eligibility")
    @PreAuthorize("hasAnyRole('ADMIN', 'RIDER')")
    public ResponseEntity<Boolean> isRiderEligible(
            @PathVariable Long riderId) {

        return ResponseEntity.ok(
                riderService.isRiderEligible(riderId)
        );
    }

    // 7. Get Available Riders
    @GetMapping("/available")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RiderResponse>> getAvailableRiders() {

        List<RiderResponse> riders = RiderMapper.toResponseList(
                riderService.getAvailableRiders()
        );

        return ResponseEntity.ok(riders);
    }
}
