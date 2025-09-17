package org.example.movieapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OmdbResponse {
    @JsonProperty("Search")
    private List<OmdbMovieResponse> search;

    @JsonProperty("totalResults")
    private Long totalResults;

    @JsonProperty("Response")
    private String response;
}
