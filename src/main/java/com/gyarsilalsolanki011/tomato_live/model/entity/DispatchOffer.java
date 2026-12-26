package com.gyarsilalsolanki011.tomato_live.model.entity;

import com.gyarsilalsolanki011.tomato_live.model.enums.DispatchOfferStatus;
import jakarta.persistence.*;

import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "dispatch_offers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_order_rider",
                        columnNames = {"order_id", "rider_id"}
                )
        },
        indexes = {
                @Index(name = "idx_offer_status", columnList = "status"),
                @Index(name = "idx_offer_expiry", columnList = "expires_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispatchOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rider_id", nullable = false)
    private Rider rider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DispatchOfferStatus status;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant respondedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

}
