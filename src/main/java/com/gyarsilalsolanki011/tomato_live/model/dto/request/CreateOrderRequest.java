package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateOrderRequest(

        @NotNull(message = "Customer ID is required")
        @Positive
        Long customerId,

        @NotNull(message = "Restaurant ID is required")
        @Positive
        Long restaurantId,

        @NotNull(message = "Order total is required")
        @DecimalMin(value = "0.01", message = "Order total must be greater than zero")
        BigDecimal total,

        @NotNull(message = "Pickup latitude is required")
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double pickupLatitude,

        @NotNull(message = "Pickup longitude is required")
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double pickupLongitude,

        @NotNull(message = "Delivery latitude is required")
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double deliveryLatitude,

        @NotNull(message = "Delivery longitude is required")
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double deliveryLongitude

) {}
