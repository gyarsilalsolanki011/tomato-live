package com.gyarsilalsolanki011.tomato_live.model.dto.request;

import com.gyarsilalsolanki011.tomato_live.model.enums.UserRole;
import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        String password,

        @NotNull(message = "Role is required")
        UserRole role

) {}
