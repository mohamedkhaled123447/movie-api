package org.example.movieapi.dto;

import lombok.*;

// MovieResponse.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieResponse {
    private Long id;
    private String title;
    private String year;
    private String imdbID;
    private String type;
    private String poster;
}
