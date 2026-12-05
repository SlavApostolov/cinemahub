package com.cinemahub.controller;

import com.cinemahub.entity.Customer;
import com.cinemahub.entity.Movie;
import com.cinemahub.repository.CustomerRepository;
import com.cinemahub.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private Long movieId;
    private Long ivanId;
    private Long mariaId;

    @BeforeEach
    void createData() {
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDurationMin(148);
        movie.setReleaseYear(2010);
        movieId = movieRepository.save(movie).getId();

        ivanId = saveCustomer("Ivan", "ivan@example.com");
        mariaId = saveCustomer("Maria", "maria@example.com");
    }

    @Test
    void reviewsCanBeAddedListedAndDeleted() throws Exception {
        String body = mockMvc.perform(post("/api/movies/" + movieId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(ivanId, 5, "Amazing")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Ivan"))
                .andExpect(jsonPath("$.stars").value(5))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        String reviewId = body.replaceAll("^\\{\"id\":(\\d+).*", "$1").trim();

        mockMvc.perform(post("/api/movies/" + movieId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(mariaId, 3, "OK")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/movies/" + movieId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(delete("/api/reviews/" + reviewId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/" + movieId + "/reviews"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void secondReviewBySameCustomerReturns409() throws Exception {
        mockMvc.perform(post("/api/movies/" + movieId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(ivanId, 4, "Good")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/movies/" + movieId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(ivanId, 1, "Changed my mind")))
                .andExpect(status().isConflict());
    }

    @Test
    void starsOutsideOneToFiveReturns400() throws Exception {
        mockMvc.perform(post("/api/movies/" + movieId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(ivanId, 6, "Too many stars")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("stars: must be less than or equal to 5"));
    }

    @Test
    void unknownMovieOrCustomerReturns404() throws Exception {
        mockMvc.perform(post("/api/movies/999999/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(ivanId, 4, "Good")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie with id 999999 was not found"));

        mockMvc.perform(post("/api/movies/" + movieId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(999999L, 4, "Good")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer with id 999999 was not found"));
    }

    private Long saveCustomer(String name, String email) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        return customerRepository.save(customer).getId();
    }

    private String reviewJson(Long customerId, int stars, String text) {
        return """
                {"customerId":%d,"stars":%d,"text":"%s"}
                """.formatted(customerId, stars, text);
    }
}
