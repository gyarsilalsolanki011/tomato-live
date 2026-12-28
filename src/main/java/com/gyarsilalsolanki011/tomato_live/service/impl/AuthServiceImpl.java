package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.exception.BadRequestException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceAlreadyExistsException;
import com.gyarsilalsolanki011.tomato_live.jwt.JwtHelper;
import com.gyarsilalsolanki011.tomato_live.mapper.AuthMapper;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.LoginRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.RegisterRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.AuthResponse;
import com.gyarsilalsolanki011.tomato_live.model.entity.User;
import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;
import com.gyarsilalsolanki011.tomato_live.repository.UserRepository;
import com.gyarsilalsolanki011.tomato_live.service.AuthService;
import com.gyarsilalsolanki011.tomato_live.utils.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final AuthenticationManager authenticationManager;

    private final JwtHelper jwtHelper;
    @Override
    public AuthResponse register(RegisterRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {

            throw new ResourceAlreadyExistsException(
                    "User already registered with email: " + email
            );
        }

        // Prevent public ADMIN registration
        if (request.role() == UserRole.ADMIN) {

            throw new BadRequestException(
                    "Admin registration is not allowed"
            );
        }

        // Create User entity
        User user = new User();

        user.setName(request.name().trim());

        user.setEmail(email);

        // Encrypt password
        user.setPassword(
                PasswordUtil.hashPassword(request.password())
        );

        user.setRole(request.role());

        user.setEnabled(true);

        // Save user
        User savedUser = userRepository.save(user);

        // Generate authentication token
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + savedUser.getRole().name()
                                )
                        )
                );

        String token = jwtHelper.generateToken(authentication);

        // Convert Entity to Response DTO
        return AuthMapper.toResponse(savedUser, token);
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Authenticate user using Spring Security
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.password()
                    )
            );
        } catch (Exception ex) {
            throw new BadRequestException(
                    "Invalid email or password"
            );
        }

        // Retrieve authenticated user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "UnAuthorised email or password"
                        )
                );

        // Generate JWT
        String token = jwtHelper.generateToken(authentication);

        // Convert Entity to Response DTO
        return AuthMapper.toResponse(user, token);
    }

}
