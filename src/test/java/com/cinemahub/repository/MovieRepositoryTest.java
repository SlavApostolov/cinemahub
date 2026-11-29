package com.cinemahub.repository;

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
        // prepare
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDurationMin(148);
        movie.setReleaseYear(2010);

        // act
        Movie saved = movieRepository.save(movie);
        Movie found = movieRepository.findById(saved.getId()).orElseThrow();

        // check
        assertEquals("Inception", found.getTitle());
    }
}
