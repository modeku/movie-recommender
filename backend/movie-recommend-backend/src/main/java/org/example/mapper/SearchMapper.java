package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.MovieDetail;
import java.util.List;

@Mapper
public interface SearchMapper {

    // 搜索 + 去重 + 默认海报
    @Select("""
        SELECT DISTINCT
            movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
            overview, release_date, runtime, director, actors, keywords, score,
            IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE title_x LIKE CONCAT('%', #{keyword}, '%')
           OR title_y LIKE CONCAT('%', #{keyword}, '%')
        ORDER BY score DESC
        """)
    List<MovieDetail> searchAllMovies(String keyword);

}