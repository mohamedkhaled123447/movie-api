package org.example.movieapi.dto;

import lombok.*;

// RatingResponse.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingResponse {
    private Long id;
    private int rating;
    private Long userId;
    private Long movieId;
}
