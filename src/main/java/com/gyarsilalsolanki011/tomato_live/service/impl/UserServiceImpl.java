package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.exception.ResourceAlreadyExistsException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceNotFoundException;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.UserUpdateRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;
import com.gyarsilalsolanki011.tomato_live.repository.UserRepository;
import com.gyarsilalsolanki011.tomato_live.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {

        String normalizedEmail = normalizeEmail(email);

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email: " + normalizedEmail
                        )
                );
    }

    @Override
    public User updateUser(Long userId, UserUpdateRequest updatedUser) {

        User existingUser = getUserById(userId);

        String normalizedEmail = normalizeEmail(updatedUser.email());

        // Check whether another user already uses this email
        userRepository.findByEmail(normalizedEmail)
                .filter(user -> !user.getId().equals(userId))
                .ifPresent(user -> {
                    throw new ResourceAlreadyExistsException(
                            "Email is already registered: " + normalizedEmail
                    );
                });

        // Update only permitted fields
        existingUser.setName(updatedUser.name());
        existingUser.setEmail(normalizedEmail);

        return userRepository.save(existingUser);
    }


    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(UserRole role) {

        return userRepository.findByRole(role);
    }

    @Override
    public void deactivateUser(Long userId) {

        User user = getUserById(userId);

        if (!user.isEnabled()) {
            return;
        }

        user.setEnabled(false);

        userRepository.save(user);
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
