package com.cinemahub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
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
class GenreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createdGenreAppearsInTheList() throws Exception {
        mockMvc.perform(post("/api/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Action\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Action"));

        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Action"));
    }

    @Test
    void genreCanBeRenamedAndDeleted() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Drama\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String body = created.getResponse().getContentAsString();
        assertTrue(body.contains("\"id\":"));
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(put("/api/genres/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Thriller\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Thriller"));

        mockMvc.perform(get("/api/genres/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Thriller"));

        mockMvc.perform(delete("/api/genres/" + id))
                .andExpect(status().isNoContent());
    }
}
