package org.example.movieapi.service;

import lombok.RequiredArgsConstructor;
import org.example.movieapi.dto.RatingRequest;
import org.example.movieapi.dto.RatingResponse;
import org.example.movieapi.entity.Movie;
import org.example.movieapi.entity.Rating;
import org.example.movieapi.entity.User;
import org.example.movieapi.mapper.RatingMapper;
import org.example.movieapi.repository.MovieRepository;
import org.example.movieapi.repository.RatingRepository;
import org.example.movieapi.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final RatingMapper ratingMapper;

    public RatingResponse addRating(RatingRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        Optional<Rating> existing = ratingRepository.findByUserAndMovie(user, movie);
        if (existing.isPresent()) {
            throw new RuntimeException("User already rated this movie");
        }

        Rating rating = Rating.builder()
                .rating(request.getRating())
                .user(user)
                .movie(movie)
                .build();

        return ratingMapper.toResponse(ratingRepository.save(rating));
    }

    public List<RatingResponse> getRatingsByMovie(Long movieId) {
        return ratingRepository.findByMovieId(movieId).stream()
                .map(ratingMapper::toResponse)
                .toList();
    }
}
