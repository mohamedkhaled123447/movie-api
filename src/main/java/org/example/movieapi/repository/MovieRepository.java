package org.example.movieapi.repository;

import org.example.movieapi.entity.Movie;

import org.example.movieapi.entity.MovieWithRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    @Query("SELECT m as movie, COALESCE(AVG(r.rating), 0) as avgRating " +
            "FROM Movie m LEFT JOIN Rating r ON r.movie = m " +
            "WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')) " +
            "GROUP BY m")
    Page<MovieWithRating> findByTitleContainingIgnoreCaseWithRating(@Param("title") String title, Pageable pageable);

    @Query("SELECT m as movie, COALESCE(AVG(r.rating), 0) as avgRating " +
            "FROM Movie m LEFT JOIN Rating r ON r.movie = m " +
            "GROUP BY m")
    Page<MovieWithRating> findMoviesWithAverageRating(Pageable pageable);

}
