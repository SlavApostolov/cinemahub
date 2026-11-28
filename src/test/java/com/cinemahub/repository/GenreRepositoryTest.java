package com.cinemahub.repository;

import com.cinemahub.entity.Genre;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("test")
class GenreRepositoryTest {

    @Autowired
    private GenreRepository genreRepository;

    @Test
    void savedGenreCanBeFoundByName() {
        Genre genre = new Genre();
        genre.setName("Action");

        genreRepository.save(genre);

        Genre found = genreRepository.findByName("Action").orElseThrow();

        assertEquals("Action", found.getName());
    }

    @Test
    void duplicateNameIsRejected() {
        Genre first = new Genre();
        first.setName("Drama");
        genreRepository.saveAndFlush(first);

        Genre second = new Genre();
        second.setName("Drama");

        assertThrows(DataIntegrityViolationException.class,
                () -> genreRepository.saveAndFlush(second));
    }
}