package com.cinemahub.dto;

public record MovieRatingResponse(
        Long movieId,
        String title,
        Double averageStars,
        Long reviewCount) {
}
