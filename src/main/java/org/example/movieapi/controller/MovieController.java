package org.example.movieapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.movieapi.dto.MovieRequest;
import org.example.movieapi.dto.MovieResponse;
import org.example.movieapi.entity.MovieWithRating;
import org.example.movieapi.mapper.MovieMapper;
import org.example.movieapi.service.MovieService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {
    private final MovieService movieService;
    private final MovieMapper movieMapper;


    @GetMapping
    public Page<MovieWithRating> getAllMovies(Pageable pageable) {
        return movieService.getAllMovies(pageable);
    }

    @GetMapping("/search")
    public Page<MovieWithRating> searchMoviesByTitle(@RequestParam String title, Pageable pageable) {
        return movieService.searchMoviesByTitle(title, pageable);
    }

    @GetMapping("/{id}")
    public MovieResponse getMovieById(@PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody MovieRequest request) {
        MovieResponse response = movieService.createMovie(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/batch-delete")
    public void deleteMovies(@RequestBody List<Long> ids) {
        movieService.batchDeleteMovies(ids);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/batch-add")
    public void batchAddMovie(@RequestBody List<MovieRequest> requests) {
        movieService.batchAddMovies(movieMapper.toListEntity(requests));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/omdb/search")
    public Page<MovieResponse> searchOmdbMovies(@RequestParam String query, Pageable pageable) {
        return movieService.searchOmdbMovies(query, pageable);
    }
}
