package com.cinemahub.repository;

import com.cinemahub.dto.MovieRatingResponse;
import com.cinemahub.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByMovieIdOrderByCreatedAtDesc(Long movieId);

    @Query("""
            select new com.cinemahub.dto.MovieRatingResponse(m.id, m.title, avg(r.stars), count(r))
            from Review r
            join r.movie m
            group by m.id, m.title
            having count(r) >= :minReviews
            order by avg(r.stars) desc, count(r) desc, m.title asc
            """)
    List<MovieRatingResponse> findTopRatedMovies(@Param("minReviews") long minReviews, Pageable pageable);
}
