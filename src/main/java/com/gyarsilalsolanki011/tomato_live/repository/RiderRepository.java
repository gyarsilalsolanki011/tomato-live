package com.gyarsilalsolanki011.tomato_live.repository;

import com.gyarsilalsolanki011.tomato_live.model.entity.Rider;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RiderRepository extends JpaRepository<Rider, Long> {

    Optional<Rider> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    List<Rider> findByAvailableTrue();

    // Find eligible riders based on availability,
    // capacity and last location update.

    @Query("""
        SELECT r
        FROM Rider r
        WHERE r.available = true
        AND r.activeOrders < r.capacity
        AND r.lastSeenAt >= :cutoff
    """)
    List<Rider> findEligibleRiders(
            @Param("cutoff") Instant cutoff
    );

    // Lock rider record during assignment.

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM Rider r
        WHERE r.id = :riderId
    """)
    Optional<Rider> findByIdForUpdate(
            @Param("riderId") Long riderId
    );

    // Atomically increment active orders
    // only when rider has available capacity.

    @Modifying
    @Query("""
        UPDATE Rider r
        SET r.activeOrders = r.activeOrders + 1
        WHERE r.id = :riderId
        AND r.available = true
        AND r.activeOrders < r.capacity
    """)
    int incrementActiveOrders(
            @Param("riderId") Long riderId
    );

    // Decrement active orders after delivery/cancellation.

    @Modifying
    @Query("""
        UPDATE Rider r
        SET r.activeOrders = r.activeOrders - 1
        WHERE r.id = :riderId
        AND r.activeOrders > 0
    """)
    int decrementActiveOrders(
            @Param("riderId") Long riderId
    );

}
