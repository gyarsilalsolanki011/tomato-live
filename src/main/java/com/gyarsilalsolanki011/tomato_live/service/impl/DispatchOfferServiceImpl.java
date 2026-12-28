package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;

import com.gyarsilalsolanki011.tomato_live.model.enums.DispatchOfferStatus;
import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;

import com.gyarsilalsolanki011.tomato_live.repository.DispatchOfferRepository;
import com.gyarsilalsolanki011.tomato_live.repository.OrderRepository;
import com.gyarsilalsolanki011.tomato_live.repository.RiderRepository;

import com.gyarsilalsolanki011.tomato_live.service.DispatchOfferService;

import com.gyarsilalsolanki011.tomato_live.exception.BadRequestException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DispatchOfferServiceImpl implements DispatchOfferService {

    private final DispatchOfferRepository dispatchOfferRepository;
    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;

    private static final int OFFER_EXPIRY_MINUTES = 2;
    private static final int RIDER_LAST_SEEN_MINUTES = 5;

    // 1. Dispatch Order
    @Override
    @Transactional
    public void dispatchOrder(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId
                        ));

        if (order.getStatus() != OrderStatus.READY) {
            throw new BadRequestException(
                    "Only READY orders can be dispatched"
            );
        }

        if (order.getRider() != null) {
            throw new BadRequestException(
                    "Order is already assigned to a rider"
            );
        }

        Instant cutoff = Instant.now()
                .minus(RIDER_LAST_SEEN_MINUTES, ChronoUnit.MINUTES);

        List<Rider> eligibleRiders =
                riderRepository.findEligibleRiders(cutoff);

        for (Rider rider : eligibleRiders) {

            // Skip riders who have already received an offer
            if (dispatchOfferRepository.existsByOrder_IdAndRider_Id(
                    orderId, rider.getId())) {
                continue;
            }

            createOffer(orderId, rider.getId());

            return;
        }

        // No eligible rider currently available.
        // A later retry can attempt dispatch again.
    }

    // 2. Create Offer
    @Override
    @Transactional
    public DispatchOffer createOffer(Long orderId, Long riderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        ));

        Rider rider = riderRepository.findByIdForUpdate(riderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found"
                        ));

        if (order.getStatus() != OrderStatus.READY
                || order.getRider() != null) {
            throw new BadRequestException(
                    "Order is not available for dispatch"
            );
        }

        if (!rider.isAvailable()
                || rider.getActiveOrders() >= rider.getCapacity()
                || rider.getUser() == null
                || !rider.getUser().isEnabled()
                || rider.getUser().getRole() != UserRole.RIDER) {

            throw new BadRequestException(
                    "Rider is not eligible for delivery"
            );
        }

        if (dispatchOfferRepository.existsByOrder_IdAndRider_Id(
                orderId, riderId)) {

            throw new BadRequestException(
                    "An offer already exists for this rider and order"
            );
        }

        DispatchOffer offer = DispatchOffer.builder()
                .order(order)
                .rider(rider)
                .status(DispatchOfferStatus.PENDING)
                .expiresAt(
                        Instant.now().plus(
                                OFFER_EXPIRY_MINUTES,
                                ChronoUnit.MINUTES
                        )
                )
                .build();

        return dispatchOfferRepository.save(offer);
    }

    // 3. Accept Offer
    @Override
    @Transactional
    public DispatchOffer acceptOffer(Long riderId, Long offerId) {

        DispatchOffer offer = dispatchOfferRepository
                .findByIdForUpdate(offerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Dispatch offer not found"
                        ));

        if (!offer.getRider().getId().equals(riderId)) {
            throw new BadRequestException(
                    "This offer does not belong to the rider"
            );
        }

        if (offer.getStatus() != DispatchOfferStatus.PENDING) {
            throw new BadRequestException(
                    "This offer is no longer pending"
            );
        }

        Instant now = Instant.now();

        if (!offer.getExpiresAt().isAfter(now)) {

            offer.setStatus(DispatchOfferStatus.EXPIRED);
            offer.setRespondedAt(now);

            dispatchOfferRepository.save(offer);

            throw new BadRequestException(
                    "This dispatch offer has expired"
            );
        }

        Long orderId = offer.getOrder().getId();

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        ));

        Rider rider = riderRepository.findByIdForUpdate(riderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found"
                        ));

        if (order.getStatus() != OrderStatus.READY
                || order.getRider() != null) {

            throw new BadRequestException(
                    "Order has already been assigned or is unavailable"
            );
        }

        if (!rider.isAvailable()
                || rider.getActiveOrders() >= rider.getCapacity()
                || !rider.getUser().isEnabled()) {

            throw new BadRequestException(
                    "Rider is no longer eligible"
            );
        }

        // Assign rider to order
        order.setRider(rider);

        // Increment active orders while holding rider lock
        rider.setActiveOrders(rider.getActiveOrders() + 1);

        // Accept offer
        offer.setStatus(DispatchOfferStatus.ACCEPTED);
        offer.setRespondedAt(now);

        orderRepository.save(order);
        riderRepository.save(rider);

        return dispatchOfferRepository.save(offer);
    }

    // 4. Reject Offer
    @Override
    @Transactional
    public DispatchOffer rejectOffer(Long riderId, Long offerId) {

        DispatchOffer offer = dispatchOfferRepository
                .findByIdForUpdate(offerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Dispatch offer not found"
                        ));

        if (!offer.getRider().getId().equals(riderId)) {
            throw new BadRequestException(
                    "This offer does not belong to the rider"
            );
        }

        if (offer.getStatus() != DispatchOfferStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending offers can be rejected"
            );
        }

        offer.setStatus(DispatchOfferStatus.REJECTED);
        offer.setRespondedAt(Instant.now());

        DispatchOffer rejectedOffer =
                dispatchOfferRepository.save(offer);

        retryDispatch(offer.getOrder().getId());

        return rejectedOffer;
    }

    // 5. Get Rider Offers
    @Override
    @Transactional(readOnly = true)
    public List<DispatchOffer> getRiderOffers(Long riderId) {

        if (!riderRepository.existsById(riderId)) {
            throw new ResourceNotFoundException(
                    "Rider not found"
            );
        }

        return dispatchOfferRepository
                .findByRider_IdOrderByCreatedAtDesc(riderId);
    }

    // 6. Expire Offers
    @Override
    @Transactional
    public void expireOffers() {

        Instant now = Instant.now();

        List<DispatchOffer> expiredOffers =
                dispatchOfferRepository
                        .findByExpiresAtBeforeAndStatus(
                                now,
                                DispatchOfferStatus.PENDING
                        );

        for (DispatchOffer offer : expiredOffers) {

            offer.setStatus(DispatchOfferStatus.EXPIRED);
            offer.setRespondedAt(now);

            dispatchOfferRepository.save(offer);

            retryDispatch(offer.getOrder().getId());
        }
    }

    // 7. Retry Dispatch
    @Override
    @Transactional
    public void retryDispatch(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        ));

        if (order.getStatus() != OrderStatus.READY
                || order.getRider() != null) {
            return;
        }

        dispatchOrder(orderId);
    }
}
