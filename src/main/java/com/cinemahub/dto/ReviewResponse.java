package com.cinemahub.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long movieId,
        Long customerId,
        String customerName,
        Integer stars,
        String text,
        LocalDateTime createdAt) {
}
