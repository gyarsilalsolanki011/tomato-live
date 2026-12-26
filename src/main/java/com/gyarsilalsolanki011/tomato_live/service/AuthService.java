package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.LoginRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.RegisterRequest;
import com.gyarsilalsolanki011.tomato_live.model.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}
