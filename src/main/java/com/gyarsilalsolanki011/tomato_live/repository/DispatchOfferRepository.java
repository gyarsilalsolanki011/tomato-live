package com.gyarsilalsolanki011.tomato_live.repository;

import com.gyarsilalsolanki011.tomato_live.model.entity.DispatchOffer;
import com.gyarsilalsolanki011.tomato_live.model.enums.DispatchOfferStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DispatchOfferRepository
        extends JpaRepository<DispatchOffer, Long> {

    List<DispatchOffer> findByRider_IdOrderByCreatedAtDesc(Long riderId);

    List<DispatchOffer> findByOrder_Id(Long orderId);

    boolean existsByOrder_IdAndRider_Id(Long orderId, Long riderId);

    @Query(value = """
        SELECT *
        FROM dispatch_offers
        WHERE id = :offerId
        FOR UPDATE
        """, nativeQuery = true)
    Optional<DispatchOffer> findByIdForUpdate(
            @Param("offerId") Long offerId
    );

    List<DispatchOffer> findByExpiresAtBeforeAndStatus(
            Instant currentTime,
            DispatchOfferStatus status
    );
}