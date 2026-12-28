package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;
import com.gyarsilalsolanki011.tomato_live.repository.RiderRepository;
import com.gyarsilalsolanki011.tomato_live.repository.UserRepository;
import com.gyarsilalsolanki011.tomato_live.service.RiderService;
import com.gyarsilalsolanki011.tomato_live.exception.BadRequestException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceAlreadyExistsException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RiderServiceImpl implements RiderService {

    private final RiderRepository riderRepository;
    private final UserRepository userRepository;

    // 1. Create Rider
    @Override
    public Rider createRider(Rider rider) {

        if (rider.getUser() == null || rider.getUser().getId() == null) {
            throw new BadRequestException("User ID is required");
        }

        Long userId = rider.getUser().getId();

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != UserRole.RIDER) {
            throw new BadRequestException(
                    "Only users with RIDER role can register as riders"
            );
        }

        if (!user.isEnabled()) {
            throw new BadRequestException(
                    "Disabled users cannot register as riders"
            );
        }

        if (riderRepository.existsByUser_Id(userId)) {
            throw new ResourceAlreadyExistsException(
                    "Rider profile already exists for this user"
            );
        }

        validateRiderDetails(rider);

        rider.setId(null);
        rider.setUser(user);
        rider.setActiveOrders(0);
        rider.setAvailable(false);
        rider.setLastSeenAt(null);

        return riderRepository.save(rider);
    }

    // 2. Get Rider By ID
    @Override
    @Transactional(readOnly = true)
    public Rider getRiderById(Long riderId) {

        return riderRepository.findById(riderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found with ID: " + riderId
                        ));
    }

    // 3. Get Rider By User ID
    @Override
    @Transactional(readOnly = true)
    public Rider getRiderByUserId(Long userId) {

        return riderRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found for user ID: " + userId
                        ));
    }

    // 4. Update Rider
    @Override
    public Rider updateRider(Long riderId, Rider updatedRider) {

        Rider existingRider = getRiderById(riderId);

        if (updatedRider.getVehicleType() == null) {
            throw new BadRequestException("Vehicle type is required");
        }

        Integer newCapacity = updatedRider.getCapacity();

        if (newCapacity == null || newCapacity <= 0) {
            throw new BadRequestException(
                    "Rider capacity must be greater than zero"
            );
        }

        if (newCapacity < existingRider.getActiveOrders()) {
            throw new BadRequestException(
                    "Capacity cannot be less than current active orders"
            );
        }

        existingRider.setVehicleType(updatedRider.getVehicleType());
        existingRider.setCapacity(newCapacity);

        return riderRepository.save(existingRider);
    }

    // 5. Update Availability
    @Override
    public Rider updateAvailability(Long riderId, boolean available) {

        Rider rider = getRiderById(riderId);

        if (available && !isEligibleForDelivery(rider)) {
            throw new BadRequestException(
                    "Rider is not eligible to become available"
            );
        }

        rider.setAvailable(available);

        if (available) {
            rider.setLastSeenAt(Instant.now());
        }

        return riderRepository.save(rider);
    }

    // 6. Check Rider Eligibility
    @Override
    @Transactional(readOnly = true)
    public boolean isRiderEligible(Long riderId) {

        Rider rider = getRiderById(riderId);

        return isEligibleForDelivery(rider);
    }

    // 7. Get Available Riders
    @Override
    @Transactional(readOnly = true)
    public List<Rider> getAvailableRiders() {

        return riderRepository.findByAvailableTrue();
    }

    // Helper method
    private boolean isEligibleForDelivery(Rider rider) {

        User user = rider.getUser();

        return user != null
                && user.isEnabled()
                && user.getRole() == UserRole.RIDER
                && rider.isAvailable()
                && rider.getCapacity() != null
                && rider.getActiveOrders() != null
                && rider.getCapacity() > rider.getActiveOrders();
    }

    // Validation
    private void validateRiderDetails(Rider rider) {

        if (rider.getVehicleType() == null) {
            throw new BadRequestException("Vehicle type is required");
        }

        if (rider.getCapacity() == null || rider.getCapacity() <= 0) {
            throw new BadRequestException(
                    "Rider capacity must be greater than zero"
            );
        }
    }
}
