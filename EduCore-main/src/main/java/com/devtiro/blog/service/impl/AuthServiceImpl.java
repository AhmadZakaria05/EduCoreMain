package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.auth.LoginRequest;
import com.devtiro.blog.dto.auth.LoginResponse;
import com.devtiro.blog.repository.AdminUserRepository;
import com.devtiro.blog.security.JwtTokenService;
import com.devtiro.blog.service.AuthService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private final AdminUserRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokens;
    private final ServiceMapper mapper;

    public AuthServiceImpl(AdminUserRepository admins, PasswordEncoder passwordEncoder,
                           JwtTokenService tokens, ServiceMapper mapper) {
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.mapper = mapper;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        var admin = admins.findByEmailIgnoreCase(request.email())
                .filter(user -> user.isActive()
                        && passwordEncoder.matches(request.password(), user.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        admin.setLastLoginAt(LocalDateTime.now());
        admins.save(admin);
        return new LoginResponse(tokens.issue(admin.getId()), "Bearer", tokens.expirationSeconds(), mapper.admin(admin));
    }
}
