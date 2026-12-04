package com.cinemahub.dto;

import java.util.List;

public record MovieResponse(
        Long id,
        String title,
        String description,
        Integer durationMin,
        Integer releaseYear,
        List<String> genres) {
}
