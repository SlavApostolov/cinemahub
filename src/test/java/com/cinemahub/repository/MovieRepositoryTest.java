package com.cinemahub.repository;

import com.cinemahub.entity.Genre;
import com.cinemahub.entity.Movie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
class MovieRepositoryTest {

    @Autowired
    private MovieRepository movieRepository;

    @Test
    void savedMovieCanBeFoundById() {
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDurationMin(148);
        movie.setReleaseYear(2010);

        Movie saved = movieRepository.save(movie);
        Movie found = movieRepository.findById(saved.getId()).orElseThrow();

        assertEquals("Inception", found.getTitle());
    }

    @Autowired
    private GenreRepository genreRepository;

    @Test
    void movieCanHaveTwoGenres() {
        Genre action = new Genre();
        action.setName("Action");
        action = genreRepository.save(action);

        Genre sciFi = new Genre();
        sciFi.setName("Sci-Fi");
        sciFi = genreRepository.save(sciFi);

        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDurationMin(148);
        movie.setReleaseYear(2010);
        movie.getGenres().add(action);
        movie.getGenres().add(sciFi);

        Movie saved = movieRepository.saveAndFlush(movie);
        Movie found = movieRepository.findById(saved.getId()).orElseThrow();

        assertEquals(2, found.getGenres().size());
    }
}
