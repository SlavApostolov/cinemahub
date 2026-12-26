package com.cinemahub.service;

import com.cinemahub.dto.MovieRatingResponse;
import com.cinemahub.dto.MovieRequest;
import com.cinemahub.dto.MovieResponse;
import com.cinemahub.entity.Genre;
import com.cinemahub.entity.Movie;
import com.cinemahub.exception.ResourceNotFoundException;
import com.cinemahub.mapper.MovieMapper;
import com.cinemahub.repository.GenreRepository;
import com.cinemahub.repository.MovieRepository;
import com.cinemahub.repository.ReviewRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final ReviewRepository reviewRepository;
    private final MovieMapper movieMapper;

    public MovieService(MovieRepository movieRepository,
                        GenreRepository genreRepository,
                        ReviewRepository reviewRepository,
                        MovieMapper movieMapper) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.reviewRepository = reviewRepository;
        this.movieMapper = movieMapper;
    }

    @Transactional(readOnly = true)
    public List<MovieRatingResponse> findTopRated(int minReviews, int limit) {
        return reviewRepository.findTopRatedMovies(minReviews, PageRequest.of(0, limit)).stream()
                .map(rating -> new MovieRatingResponse(
                        rating.movieId(),
                        rating.title(),
                        Math.round(rating.averageStars() * 10) / 10.0,
                        rating.reviewCount()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> findAll() {
        return movieRepository.findAll().stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MovieResponse findById(Long id) {
        return movieMapper.toResponse(getMovie(id));
    }

    public MovieResponse create(MovieRequest request) {
        Movie movie = movieMapper.toEntity(request);
        movie.setGenres(findGenres(request.genreIds()));
        return movieMapper.toResponse(movieRepository.save(movie));
    }

    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = getMovie(id);
        movieMapper.updateEntity(movie, request);
        movie.setGenres(findGenres(request.genreIds()));
        return movieMapper.toResponse(movieRepository.save(movie));
    }

    public void delete(Long id) {
        movieRepository.delete(getMovie(id));
    }

    private Movie getMovie(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", id));
    }

    private Set<Genre> findGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(genreIds));
        if (genres.size() != genreIds.size()) {
            Set<Long> foundIds = new HashSet<>();
            genres.forEach(genre -> foundIds.add(genre.getId()));
            Long missingId = genreIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .findFirst()
                    .orElseThrow();
            throw new ResourceNotFoundException("Genre", missingId);
        }
        return genres;
    }
}
