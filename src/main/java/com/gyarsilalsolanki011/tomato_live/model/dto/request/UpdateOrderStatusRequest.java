package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import com.gyarsilalsolanki011.tomato_live.model.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(

        @NotNull(message = "Order status is required")
        OrderStatus status

) {}
