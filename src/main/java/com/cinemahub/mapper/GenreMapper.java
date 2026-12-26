package com.cinemahub.mapper;

import com.cinemahub.dto.GenreRequest;
import com.cinemahub.dto.GenreResponse;
import com.cinemahub.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class GenreMapper {

    public Genre toEntity(GenreRequest request) {
        Genre genre = new Genre();
        genre.setName(request.name());
        return genre;
    }

    public GenreResponse toResponse(Genre genre) {
        return new GenreResponse(genre.getId(), genre.getName());
    }
}
