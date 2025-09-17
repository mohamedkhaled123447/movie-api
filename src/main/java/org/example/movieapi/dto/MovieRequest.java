package org.example.movieapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

// MovieRequest.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieRequest {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Year is required")
    private String year;

    @NotBlank(message = "IMDB ID is required")
    private String imdbID;

    @NotBlank(message = "Type is required")
    private String type;

    @NotBlank(message = "Poster URL is required")
    private String poster;
}

