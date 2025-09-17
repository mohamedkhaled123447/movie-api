package org.example.movieapi.repository;

import org.example.movieapi.entity.Movie;
import org.example.movieapi.entity.Rating;
import org.example.movieapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Page<Rating> findByMovieId(Long movieId, Pageable pageable);
    Optional<Rating> findByUserAndMovie(User user, Movie movie);
    List<Rating> findByMovieId(Long movieId);
}
