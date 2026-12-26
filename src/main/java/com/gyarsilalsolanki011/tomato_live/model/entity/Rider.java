package com.gyarsilalsolanki011.tomato_live.model.entity;

import com.gyarsilalsolanki011.tomato_live.model.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "riders",
        indexes = {
                @Index(name = "idx_rider_availability", columnList = "available")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false)
    private Integer activeOrders;

    @Column(nullable = false)
    private boolean available;

    private Instant lastSeenAt;

    @Version
    private Long version;

}
