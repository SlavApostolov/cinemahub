package com.cinemahub.service;

import com.cinemahub.dto.ReviewRequest;
import com.cinemahub.dto.ReviewResponse;
import com.cinemahub.entity.Customer;
import com.cinemahub.entity.Movie;
import com.cinemahub.entity.Review;
import com.cinemahub.exception.ResourceNotFoundException;
import com.cinemahub.mapper.ReviewMapper;
import com.cinemahub.repository.CustomerRepository;
import com.cinemahub.repository.MovieRepository;
import com.cinemahub.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private MovieRepository movieRepository;
    @Mock
    private CustomerRepository customerRepository;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepository, movieRepository, customerRepository, new ReviewMapper());
    }

    private Movie movie(Long id) {
        Movie movie = new Movie();
        movie.setId(id);
        return movie;
    }

    private Customer customer(Long id, String name) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName(name);
        return customer;
    }

    @Test
    void createSavesReviewForMovieAndCustomer() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie(1L)));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L, "Ana")));
        when(reviewRepository.saveAndFlush(any(Review.class))).thenAnswer(call -> call.getArgument(0));

        ReviewResponse response = reviewService.create(1L, new ReviewRequest(2L, 5, "Great"));

        assertEquals(1L, response.movieId());
        assertEquals(2L, response.customerId());
        assertEquals("Ana", response.customerName());
        assertEquals(5, response.stars());
        assertEquals("Great", response.text());
    }

    @Test
    void createWithMissingMovieThrowsNotFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> reviewService.create(1L, new ReviewRequest(2L, 5, null)));

        assertEquals("Movie with id 1 was not found", ex.getMessage());
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void createWithMissingCustomerThrowsNotFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie(1L)));
        when(customerRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> reviewService.create(1L, new ReviewRequest(2L, 5, null)));

        assertEquals("Customer with id 2 was not found", ex.getMessage());
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void findByMovieThrowsNotFoundWhenMovieDoesNotExist() {
        when(movieRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.findByMovie(1L));
        verify(reviewRepository, never()).findByMovieIdOrderByCreatedAtDesc(any());
    }

    @Test
    void findByMovieReturnsItsReviews() {
        Review review = new Review();
        review.setId(10L);
        review.setMovie(movie(1L));
        review.setCustomer(customer(2L, "Ana"));
        review.setStars(4);
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(reviewRepository.findByMovieIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(review));

        List<ReviewResponse> result = reviewService.findByMovie(1L);

        assertEquals(1, result.size());
        assertEquals(4, result.get(0).stars());
    }

    @Test
    void deleteThrowsNotFoundForMissingReview() {
        when(reviewRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reviewService.delete(10L));
        verify(reviewRepository, never()).delete(any());
    }

    @Test
    void deleteRemovesTheReview() {
        Review review = new Review();
        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));

        reviewService.delete(10L);

        verify(reviewRepository).delete(review);
    }
}
