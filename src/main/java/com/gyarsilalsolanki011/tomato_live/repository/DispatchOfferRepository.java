package com.gyarsilalsolanki011.tomato_live.repository;

import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;
import com.gyarsilalsolanki011.tomato_live.model.enums.DispatchOfferStatus;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface DispatchOfferRepository
        extends JpaRepository<DispatchOffer, Long> {

    // Retrieve rider offers

    List<DispatchOffer> findByRider_IdOrderByCreatedAtDesc(
            Long riderId
    );

    // Retrieve pending rider offers

    List<DispatchOffer> findByRider_IdAndStatus(
            Long riderId,
            DispatchOfferStatus status
    );

    // Find pending offer for an order

    Optional<DispatchOffer> findByOrder_IdAndStatus(
            Long orderId,
            DispatchOfferStatus status
    );

    // Prevent duplicate offers

    boolean existsByOrder_IdAndRider_Id(
            Long orderId,
            Long riderId
    );

    // Find expired offers

    List<DispatchOffer> findByStatusAndExpiresAtBefore(
            DispatchOfferStatus status,
            Instant currentTime
    );

    // Lock offer during rider acceptance

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM DispatchOffer d
        WHERE d.id = :offerId
    """)
    Optional<DispatchOffer> findByIdForUpdate(
            @Param("offerId") Long offerId
    );

}
