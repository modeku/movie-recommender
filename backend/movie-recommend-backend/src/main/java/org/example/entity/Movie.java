package org.example.entity;

import lombok.Data;

@Data
public class Movie {
    private Long movieId;
    private Long imdbId;
    private Long tmdbId;
    private String title_x;
    private String genres_x;
    private Double id_x;
    private String title_y;
    private String overview;
    private String release_date;
    private Double runtime;
    private String genres_y;
    private Double id_y;
    private String director;
    private String actors;
    private Double id;
    private String keywords;
    private Double score;
    private String poster;
    // 推荐匹配度 0~1
    private Double matchScore;

    // 推荐理由（不参与数据库映射，仅用于传输）
    private transient String reason;
}