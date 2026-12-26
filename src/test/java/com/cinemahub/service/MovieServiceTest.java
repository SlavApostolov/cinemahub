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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;
    @Mock
    private GenreRepository genreRepository;
    @Mock
    private ReviewRepository reviewRepository;

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService(movieRepository, genreRepository, reviewRepository, new MovieMapper());
    }

    private Genre genre(Long id, String name) {
        Genre genre = new Genre();
        genre.setId(id);
        genre.setName(name);
        return genre;
    }

    @Test
    void createSavesMovieWithItsGenres() {
        when(genreRepository.findAllById(Set.of(1L, 2L)))
                .thenReturn(List.of(genre(1L, "Drama"), genre(2L, "Action")));
        when(movieRepository.save(any(Movie.class))).thenAnswer(call -> call.getArgument(0));

        MovieResponse response = movieService.create(
                new MovieRequest("Heat", "Crime story", 170, 1995, Set.of(1L, 2L)));

        assertEquals("Heat", response.title());
        assertEquals(List.of("Action", "Drama"), response.genres());
        verify(movieRepository).save(any(Movie.class));
    }

    @Test
    void createWithoutGenreIdsGivesMovieWithNoGenres() {
        when(movieRepository.save(any(Movie.class))).thenAnswer(call -> call.getArgument(0));

        MovieResponse response = movieService.create(
                new MovieRequest("Heat", null, 170, 1995, null));

        assertEquals(List.of(), response.genres());
        verify(genreRepository, never()).findAllById(any());
    }

    @Test
    void createWithUnknownGenreThrowsNotFoundAndSavesNothing() {
        when(genreRepository.findAllById(Set.of(1L, 99L)))
                .thenReturn(List.of(genre(1L, "Drama")));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> movieService.create(new MovieRequest("Heat", null, 170, 1995, Set.of(1L, 99L))));

        assertEquals("Genre with id 99 was not found", ex.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void findByIdThrowsNotFoundForMissingMovie() {
        when(movieRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> movieService.findById(5L));
    }

    @Test
    void updateChangesTheExistingMovie() {
        Movie movie = new Movie();
        movie.setId(5L);
        movie.setTitle("Old");
        when(movieRepository.findById(5L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(movie)).thenReturn(movie);

        MovieResponse response = movieService.update(5L,
                new MovieRequest("New", "text", 100, 2000, Set.of()));

        assertEquals("New", response.title());
        assertEquals(2000, response.releaseYear());
    }

    @Test
    void deleteThrowsNotFoundForMissingMovie() {
        when(movieRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> movieService.delete(5L));
        verify(movieRepository, never()).delete(any());
    }

    @Test
    void deleteRemovesTheMovie() {
        Movie movie = new Movie();
        when(movieRepository.findById(5L)).thenReturn(Optional.of(movie));

        movieService.delete(5L);

        verify(movieRepository).delete(movie);
    }

    @Test
    void topRatedRoundsAverageToOneDecimal() {
        when(reviewRepository.findTopRatedMovies(2L, PageRequest.of(0, 5)))
                .thenReturn(List.of(new MovieRatingResponse(1L, "Heat", 4.666666, 3L)));

        List<MovieRatingResponse> result = movieService.findTopRated(2, 5);

        assertEquals(1, result.size());
        assertEquals(4.7, result.get(0).averageStars());
        assertEquals(3L, result.get(0).reviewCount());
    }
}
