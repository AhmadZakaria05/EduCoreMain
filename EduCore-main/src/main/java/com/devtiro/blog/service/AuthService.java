package com.devtiro.blog.service;

import com.devtiro.blog.dto.auth.LoginRequest;
import com.devtiro.blog.dto.auth.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
