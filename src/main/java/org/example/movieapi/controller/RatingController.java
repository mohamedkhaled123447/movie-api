package org.example.movieapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.movieapi.dto.RatingRequest;
import org.example.movieapi.dto.RatingResponse;
import org.example.movieapi.service.RatingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public RatingResponse addRating(@Valid @RequestBody RatingRequest request) {
        return ratingService.addRating(request);
    }

    @GetMapping("/movie/{movieId}")
    public List<RatingResponse> getRatingsByMovie(@PathVariable Long movieId) {
        return ratingService.getRatingsByMovie(movieId);
    }
}

