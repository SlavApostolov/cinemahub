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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final CustomerRepository customerRepository;
    private final ReviewMapper reviewMapper;

    public ReviewService(ReviewRepository reviewRepository,
                         MovieRepository movieRepository,
                         CustomerRepository customerRepository,
                         ReviewMapper reviewMapper) {
        this.reviewRepository = reviewRepository;
        this.movieRepository = movieRepository;
        this.customerRepository = customerRepository;
        this.reviewMapper = reviewMapper;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findByMovie(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie", movieId);
        }
        return reviewRepository.findByMovieIdOrderByCreatedAtDesc(movieId).stream()
                .map(reviewMapper::toResponse)
                .toList();
    }

    public ReviewResponse create(Long movieId, ReviewRequest request) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", movieId));
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));

        Review review = new Review();
        review.setMovie(movie);
        review.setCustomer(customer);
        review.setStars(request.stars());
        review.setText(request.text());

        return reviewMapper.toResponse(reviewRepository.saveAndFlush(review));
    }

    public void delete(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));
        reviewRepository.delete(review);
    }
}
