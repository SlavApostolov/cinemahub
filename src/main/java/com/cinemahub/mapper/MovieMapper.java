package com.cinemahub.mapper;

import com.cinemahub.dto.MovieRequest;
import com.cinemahub.dto.MovieResponse;
import com.cinemahub.entity.Genre;
import com.cinemahub.entity.Movie;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovieMapper {

    public Movie toEntity(MovieRequest request) {
        Movie movie = new Movie();
        updateEntity(movie, request);
        return movie;
    }

    public void updateEntity(Movie movie, MovieRequest request) {
        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setDurationMin(request.durationMin());
        movie.setReleaseYear(request.releaseYear());
    }

    public MovieResponse toResponse(Movie movie) {
        List<String> genreNames = movie.getGenres().stream()
                .map(Genre::getName)
                .sorted()
                .toList();
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getDurationMin(),
                movie.getReleaseYear(),
                genreNames);
    }
}
