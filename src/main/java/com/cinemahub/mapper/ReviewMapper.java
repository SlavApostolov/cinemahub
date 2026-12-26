package com.cinemahub.mapper;

import com.cinemahub.dto.ReviewResponse;
import com.cinemahub.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getMovie().getId(),
                review.getCustomer().getId(),
                review.getCustomer().getName(),
                review.getStars(),
                review.getText(),
                review.getCreatedAt());
    }
}
