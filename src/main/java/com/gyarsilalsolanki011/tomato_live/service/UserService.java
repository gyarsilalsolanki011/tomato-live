package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.UserUpdateRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;

import java.util.List;

public interface UserService {

    User getUserById(Long userId);

    User getUserByEmail(String email);

    User updateUser(Long userId, UserUpdateRequest request);

    List<User> getUsersByRole(UserRole role);

    void deactivateUser(Long userId);

}
