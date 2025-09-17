package org.example.movieapi.mapper;

import org.example.movieapi.dto.RatingResponse;
import org.example.movieapi.entity.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "movie.id", target = "movieId")
    RatingResponse toResponse(Rating rating);
}
