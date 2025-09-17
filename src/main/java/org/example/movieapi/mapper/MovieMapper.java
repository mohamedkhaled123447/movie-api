package org.example.movieapi.mapper;

import org.example.movieapi.dto.MovieRequest;
import org.example.movieapi.dto.MovieResponse;
import org.example.movieapi.entity.Movie;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MovieMapper {
    Movie toEntity(MovieRequest request);
    MovieResponse toResponse(Movie movie);
    List<Movie> toListEntity(List<MovieRequest> requests);
}
