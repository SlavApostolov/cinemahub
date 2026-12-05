package com.cinemahub.controller;

import com.cinemahub.entity.Customer;
import com.cinemahub.entity.Movie;
import com.cinemahub.entity.Review;
import com.cinemahub.repository.CustomerRepository;
import com.cinemahub.repository.MovieRepository;
import com.cinemahub.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TopRatedMoviesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    private final List<Customer> customers = new ArrayList<>();

    @BeforeEach
    void createData() {
        for (int i = 1; i <= 3; i++) {
            Customer customer = new Customer();
            customer.setName("Customer " + i);
            customer.setEmail("customer" + i + "@example.com");
            customers.add(customerRepository.save(customer));
        }

        Movie inception = saveMovie("Inception");
        Movie alien = saveMovie("Alien");
        Movie cats = saveMovie("Cats");
        Movie unknown = saveMovie("Unrated Movie");

        review(inception, 0, 5);
        review(inception, 1, 4);
        review(alien, 0, 5);
        review(alien, 1, 5);
        review(alien, 2, 4);
        review(cats, 0, 1);
        review(cats, 1, 2);
        review(unknown, 0, 5);
    }

    @Test
    void moviesAreSortedByAverageStars() throws Exception {
        mockMvc.perform(get("/api/movies/top-rated"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].title").value("Unrated Movie"))
                .andExpect(jsonPath("$[1].title").value("Alien"))
                .andExpect(jsonPath("$[1].averageStars").value(4.7))
                .andExpect(jsonPath("$[1].reviewCount").value(3))
                .andExpect(jsonPath("$[2].title").value("Inception"))
                .andExpect(jsonPath("$[2].averageStars").value(4.5))
                .andExpect(jsonPath("$[3].title").value("Cats"));
    }

    @Test
    void minReviewsFiltersOutMoviesWithFewReviews() throws Exception {
        mockMvc.perform(get("/api/movies/top-rated").param("minReviews", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].title").value("Alien"));

        mockMvc.perform(get("/api/movies/top-rated").param("minReviews", "3"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Alien"));
    }

    @Test
    void limitReturnsOnlyTheBestMovies() throws Exception {
        mockMvc.perform(get("/api/movies/top-rated").param("minReviews", "2").param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Alien"));
    }

    @Test
    void invalidParametersReturn400() throws Exception {
        mockMvc.perform(get("/api/movies/top-rated").param("limit", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/movies/top-rated").param("minReviews", "abc"))
                .andExpect(status().isBadRequest());
    }

    private Movie saveMovie(String title) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setDurationMin(120);
        movie.setReleaseYear(2000);
        return movieRepository.save(movie);
    }

    private void review(Movie movie, int customerIndex, int stars) {
        Review review = new Review();
        review.setMovie(movie);
        review.setCustomer(customers.get(customerIndex));
        review.setStars(stars);
        reviewRepository.save(review);
    }
}
