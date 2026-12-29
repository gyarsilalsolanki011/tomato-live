package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.exception.BadRequestException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceNotFoundException;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.RiderLocationUpdate;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.RiderLocationResponse;

import com.gyarsilalsolanki011.tomato_live.repository.RiderRepository;
import com.gyarsilalsolanki011.tomato_live.service.RiderLocationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.connection.RedisGeoCommands.GeoLocation;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RiderLocationServiceImpl implements RiderLocationService {

    private final StringRedisTemplate redisTemplate;
    private final RiderRepository riderRepository;

    private static final String RIDER_LOCATION_KEY = "rider:locations";

    private static final String RIDER_LAST_SEEN_KEY = "rider:last-seen:";

    @Value("${rider.location.online-timeout-seconds:60}")
    private long onlineTimeoutSeconds;


    // --------------------------------------------------
    // UPDATE RIDER LOCATION
    // --------------------------------------------------

    @Override
    public void updateLocation(
            Long riderId,
            RiderLocationUpdate request
    ) {

        // Validate rider
        if (!riderRepository.existsById(riderId)) {

            throw new ResourceNotFoundException(
                    "Rider not found with ID: " + riderId
            );
        }

        validateCoordinates(
                request.latitude(),
                request.longitude()
        );

        String riderKey = String.valueOf(riderId);

        Instant now = Instant.now();

        GeoOperations<String, String> geoOperations =
                redisTemplate.opsForGeo();

        // Store rider location in Redis GEO
        geoOperations.add(
                RIDER_LOCATION_KEY,
                new Point(
                        request.longitude(),
                        request.latitude()
                ),
                riderKey
        );

        // Update last seen timestamp with TTL
        redisTemplate.opsForValue().set(
                RIDER_LAST_SEEN_KEY + riderId,
                now.toString(),
                onlineTimeoutSeconds,
                TimeUnit.SECONDS
        );

        log.debug(
                "Rider location updated. Rider ID: {}, Latitude: {}, Longitude: {}",
                riderId,
                request.latitude(),
                request.longitude()
        );
    }


    // --------------------------------------------------
    // GET RIDER LOCATION
    // --------------------------------------------------

    @Override
    public RiderLocationResponse getRiderLocation(Long riderId) {

        GeoOperations<String, String> geoOperations =
                redisTemplate.opsForGeo();

        List<Point> positions = geoOperations.position(
                RIDER_LOCATION_KEY,
                String.valueOf(riderId)
        );

        if (positions == null || positions.isEmpty()
                || positions.get(0) == null) {

            throw new ResourceNotFoundException(
                    "Location not found for rider ID: " + riderId
            );
        }

        Point point = positions.get(0);

        String lastSeen = redisTemplate.opsForValue().get(
                RIDER_LAST_SEEN_KEY + riderId
        );

        if (lastSeen == null) {

            throw new ResourceNotFoundException(
                    "Rider location is no longer active: " + riderId
            );
        }

        Instant updatedAt = Instant.parse(lastSeen);

        return new RiderLocationResponse(
                riderId,
                point.getY(),
                point.getX(),
                updatedAt,
                true
        );
    }


    // --------------------------------------------------
    // FIND NEARBY RIDERS
    // --------------------------------------------------

    @Override
    public List<Long> findNearbyRiders(
            Double latitude,
            Double longitude,
            Double radiusInKm
    ) {

        validateCoordinates(latitude, longitude);

        if (radiusInKm == null
                || !Double.isFinite(radiusInKm)
                || radiusInKm <= 0) {

            throw new BadRequestException(
                    "Radius must be greater than zero."
            );
        }

        GeoOperations<String, String> geoOperations =
                redisTemplate.opsForGeo();

        // Search nearby riders using Redis GEO
        GeoResults<GeoLocation<String>> results =
                geoOperations.radius(
                        RIDER_LOCATION_KEY,
                        new Circle(
                                new Point(longitude, latitude),
                                new Distance(
                                        radiusInKm,
                                        Metrics.KILOMETERS
                                )
                        ),
                        RedisGeoCommands.GeoRadiusCommandArgs
                                .newGeoRadiusArgs()
                                .sortAscending()
                                .limit(1000)
                );

        if (results == null) {
            return List.of();
        }

        return results.getContent()
                .stream()
                .map(result -> Long.valueOf(
                        result.getContent().getName()
                ))
                // Exclude offline riders
                .filter(this::isRiderOnline)
                .toList();
    }


    // --------------------------------------------------
    // CHECK RIDER ONLINE STATUS
    // --------------------------------------------------

    @Override
    public boolean isRiderOnline(Long riderId) {

        String lastSeen = redisTemplate.opsForValue().get(
                RIDER_LAST_SEEN_KEY + riderId
        );

        return lastSeen != null;
    }


    // --------------------------------------------------
    // REMOVE RIDER LOCATION
    // --------------------------------------------------

    @Override
    public void removeRiderLocation(Long riderId) {

        String riderKey = String.valueOf(riderId);

        GeoOperations<String, String> geoOperations =
                redisTemplate.opsForGeo();

        // Remove rider from GEO index
        geoOperations.remove(
                RIDER_LOCATION_KEY,
                riderKey
        );

        // Remove online status
        redisTemplate.delete(
                RIDER_LAST_SEEN_KEY + riderId
        );

        log.info(
                "Rider location removed. Rider ID: {}",
                riderId
        );
    }


    // --------------------------------------------------
    // VALIDATE COORDINATES
    // --------------------------------------------------

    private void validateCoordinates(
            Double latitude,
            Double longitude
    ) {

        if (latitude == null
                || longitude == null
                || !Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90
                || latitude > 90
                || longitude < -180
                || longitude > 180) {

            throw new BadRequestException(
                    "Invalid latitude or longitude coordinates."
            );
        }
    }

}
