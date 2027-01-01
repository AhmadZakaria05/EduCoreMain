package com.devtiro.blog.dto.client;

import java.time.LocalDateTime;

public record ClientResponse(
        Long id,
        String name,
        String email,
        String phone,
        String organization,
        String city,
        String country,
        String organizationType,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
