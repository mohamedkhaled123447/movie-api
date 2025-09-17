package org.example.movieapi.service;

import lombok.RequiredArgsConstructor;
import org.example.movieapi.dto.MovieRequest;
import org.example.movieapi.dto.MovieResponse;
import org.example.movieapi.dto.OmdbResponse;
import org.example.movieapi.entity.Movie;
import org.example.movieapi.entity.MovieWithRating;
import org.example.movieapi.mapper.MovieMapper;
import org.example.movieapi.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;
    private final RestTemplate restTemplate;
    @Value("${omdb.api.url}")
    private String OMDB_API_URL;


    public Page<MovieWithRating> getAllMovies(Pageable pageable) {
        return movieRepository.findMoviesWithAverageRating(pageable);
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        return movieMapper.toResponse(movie);
    }

    public MovieResponse createMovie(MovieRequest request) {
        Movie movie = movieMapper.toEntity(request);
        return movieMapper.toResponse(movieRepository.save(movie));
    }

    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }

    public void batchDeleteMovies(List<Long> ids) {
        movieRepository.deleteAllById(ids);
    }

    public void batchAddMovies(List<Movie> requests) {
        movieRepository.saveAll(requests);
    }

    public Page<MovieWithRating> searchMoviesByTitle(String title, Pageable pageable) {
        return movieRepository.findByTitleContainingIgnoreCaseWithRating(title, pageable);
    }

    public Page<MovieResponse> searchOmdbMovies(String query, Pageable pageable) {
        try {
            String url = OMDB_API_URL + "&s=" + query + "&page=" + pageable.getPageNumber();
            OmdbResponse response = restTemplate.getForObject(url, OmdbResponse.class);
            List<MovieResponse> movieResponses = response
                    .getSearch()
                    .stream()
                    .map(omdbMovieResponse ->
                            MovieResponse.builder()
                                    .poster(omdbMovieResponse.getPoster())
                                    .type(omdbMovieResponse.getType())
                                    .title(omdbMovieResponse.getTitle())
                                    .year(omdbMovieResponse.getYear())
                                    .imdbID(omdbMovieResponse.getImdbID())
                                    .build()).toList();
            return new PageImpl<>(movieResponses, pageable, response.getTotalResults());
        } catch (RestClientException e) {
            throw new RuntimeException("Error connecting to OMDB API: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error while fetching movies from OMDB API: " + e.getMessage(), e);
        }
    }

}
