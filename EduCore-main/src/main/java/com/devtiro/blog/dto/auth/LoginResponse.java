package com.devtiro.blog.dto.auth;

import com.devtiro.blog.dto.admin.AdminUserResponse;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        AdminUserResponse admin
) {
}
