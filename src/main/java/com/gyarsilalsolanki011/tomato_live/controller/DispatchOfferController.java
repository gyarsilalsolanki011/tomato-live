package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.mapper.DispatchOfferMapper;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.DispatchOfferResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;
import com.gyarsilalsolanki011.tomato_live.service.DispatchOfferService;
import com.gyarsilalsolanki011.tomato_live.service.RiderService;
import com.gyarsilalsolanki011.tomato_live.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class DispatchOfferController {

    private final DispatchOfferService dispatchOfferService;
    private final RiderService riderService;
    private final UserService userService;

    // 1. Initiate order dispatch
    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> dispatchOrder(
            @PathVariable Long orderId) {

        dispatchOfferService.dispatchOrder(orderId);

        return ResponseEntity.accepted().build();
    }

    // 2. Accept dispatch offer
    @PatchMapping("/offers/{offerId}/accept")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<DispatchOfferResponse> acceptOffer(
            @PathVariable Long offerId,
            Authentication authentication) {

        Long riderId = getAuthenticatedRiderId(authentication);

        DispatchOffer offer = dispatchOfferService.acceptOffer(
                riderId,
                offerId
        );

        return ResponseEntity.ok(
                DispatchOfferMapper.toResponse(offer)
        );
    }

    // 3. Reject dispatch offer
    @PatchMapping("/offers/{offerId}/reject")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<DispatchOfferResponse> rejectOffer(
            @PathVariable Long offerId,
            Authentication authentication) {

        Long riderId = getAuthenticatedRiderId(authentication);

        DispatchOffer offer = dispatchOfferService.rejectOffer(
                riderId,
                offerId
        );

        return ResponseEntity.ok(
                DispatchOfferMapper.toResponse(offer)
        );
    }

    // 4. Get current rider's offers
    @GetMapping("/offers/my-offers")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<List<DispatchOfferResponse>> getMyOffers(
            Authentication authentication) {

        Long riderId = getAuthenticatedRiderId(authentication);

        List<DispatchOfferResponse> offers =
                DispatchOfferMapper.toResponseList(
                        dispatchOfferService.getRiderOffers(riderId)
                );

        return ResponseEntity.ok(offers);
    }

    // 5. Retry order dispatch
    @PostMapping("/orders/{orderId}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> retryDispatch(
            @PathVariable Long orderId) {

        dispatchOfferService.retryDispatch(orderId);

        return ResponseEntity.accepted().build();
    }

    // Helper: Resolve authenticated rider
    private Long getAuthenticatedRiderId(
            Authentication authentication) {

        var user = userService.getUserByEmail(
                authentication.getName()
        );

        return riderService.getRiderByUserId(
                user.getId()
        ).getId();
    }
}
