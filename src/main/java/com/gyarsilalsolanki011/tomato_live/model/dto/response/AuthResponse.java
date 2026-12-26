package com.gyarsilalsolanki011.tomato_live.model.dto.response;

import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;

public record AuthResponse(

        String token,

        String tokenType,

        Long userId,

        String name,

        String email,

        UserRole role

) {}
