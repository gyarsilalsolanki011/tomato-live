package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;

import java.time.Instant;

public record UserResponse(

        Long id,

        String name,

        String email,

        UserRole role,

        boolean enabled,

        Instant createdAt

) {}
