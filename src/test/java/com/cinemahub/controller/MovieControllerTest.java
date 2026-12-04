package com.cinemahub.controller;

import com.cinemahub.entity.Genre;
import com.cinemahub.repository.GenreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GenreRepository genreRepository;

    private Long actionId;
    private Long sciFiId;

    @BeforeEach
    void createGenres() {
        actionId = saveGenre("Action");
        sciFiId = saveGenre("Sci-Fi");
    }

    @Test
    void createdMovieShowsGenreNames() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movieJson("Inception", 148, 2010, actionId + "," + sciFiId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.genres[0]").value("Action"))
                .andExpect(jsonPath("$.genres[1]").value("Sci-Fi"));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void movieCanBeUpdatedAndDeleted() throws Exception {
        String body = mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movieJson("Alien", 117, 1979, String.valueOf(sciFiId))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(put("/api/movies/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movieJson("Aliens", 137, 1986, String.valueOf(actionId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Aliens"))
                .andExpect(jsonPath("$.genres[0]").value("Action"));

        mockMvc.perform(delete("/api/movies/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownGenreIdReturns404() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movieJson("Inception", 148, 2010, actionId + ",999999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Genre with id 999999 was not found"));
    }

    @Test
    void invalidMovieReturns400() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movieJson("", -5, 1500, "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("title")))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("durationMin")))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("releaseYear")));
    }

    private Long saveGenre(String name) {
        Genre genre = new Genre();
        genre.setName(name);
        return genreRepository.save(genre).getId();
    }

    private String movieJson(String title, int duration, int year, String genreIds) {
        return """
                {"title":"%s","durationMin":%d,"releaseYear":%d,"genreIds":[%s]}
                """.formatted(title, duration, year, genreIds);
    }
}
