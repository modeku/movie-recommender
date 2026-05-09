package org.example.mapper;

import org.example.entity.Movie;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface MovieMapper {

    // 首页推荐 + 默认海报
    @Select("""
        SELECT movieId, tmdbId, title_x, genres_x, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        LIMIT 12
    """)
    List<Movie> getHomeMovies();

    // 随机换一批 + 默认海报
    @Select("""
        SELECT movieId, tmdbId, title_x, genres_x, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        ORDER BY RAND() LIMIT 12
    """)
    List<Movie> getRandomHomeMovies();
}