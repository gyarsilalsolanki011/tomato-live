package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.LoginRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.RegisterRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.AuthResponse;
import com.gyarsilalsolanki011.tomato_live.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // health check
    @GetMapping("/health-check")
    public ResponseEntity<String> healthCheck(){
        return ResponseEntity.ok("I am Healthy");
    }

    // Register User
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Login User
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}
