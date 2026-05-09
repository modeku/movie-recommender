package org.example.entity;

import lombok.Data;

@Data
public class MovieDetail {
    private Integer movieId;
    private Integer imdbId;
    private Integer tmdbId;
    private String title_x;
    private String genres_x;
    private String title_y;
    private String genres_y;
    private String overview;
    private String release_date;
    private Integer runtime;
    private String director;
    private String actors;
    private String keywords;
    private Double score;
}