package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.AuthResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;

public class AuthMapper {

    private AuthMapper() {
        // Prevent object creation
    }

    public static AuthResponse toResponse(User user, String token) {

        if (user == null) {
            return null;
        }

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
