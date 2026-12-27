package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.mapper.UserMapper;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.UserUpdateRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.UserResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;
import com.gyarsilalsolanki011.tomato_live.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Get currently authenticated user
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName()
        );

        return ResponseEntity.ok(UserMapper.toResponse(user));
    }

    // Update currently authenticated user
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            Authentication authentication,
            @Valid @RequestBody UserUpdateRequest request) {

        User existingUser = userService.getUserByEmail(
                authentication.getName()
        );

        User result = userService.updateUser(
                existingUser.getId(),
                request
        );

        return ResponseEntity.ok(UserMapper.toResponse(result));
    }

    // Get user by ID (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long userId) {

        User user = userService.getUserById(userId);

        return ResponseEntity.ok(UserMapper.toResponse(user));
    }

    // Get user by email (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(
            @PathVariable String email) {

        User user = userService.getUserByEmail(email);

        return ResponseEntity.ok(UserMapper.toResponse(user));
    }

    // Get users by role (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserResponse>> getUsersByRole(
            @PathVariable UserRole role) {

        List<User> users = userService.getUsersByRole(role);

        return ResponseEntity.ok(
                UserMapper.toResponseList(users)
        );
    }

    // Deactivate user (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{userId}/deactivate")
    public ResponseEntity<Void> deactivateUser(
            @PathVariable Long userId) {

        userService.deactivateUser(userId);

        return ResponseEntity.noContent().build();
    }
}