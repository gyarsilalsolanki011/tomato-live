package com.gyarsilalsolanki011.tomato_live.mapper;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.UserResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;

import java.util.List;

public class UserMapper {

    private UserMapper() {
        // Utility class
    }

    public static UserResponse toResponse(User user) {

        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }

    public static List<UserResponse> toResponseList(List<User> users) {

        return users.stream()
                .map(UserMapper::toResponse)
                .toList();
    }

}
