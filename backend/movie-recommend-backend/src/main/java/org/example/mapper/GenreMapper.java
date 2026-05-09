package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.MovieDetail;
import java.util.List;

@Mapper
public interface GenreMapper {

    // 分类页面精选：固定返回 16 条，不重复，分类精准 + 默认海报
    @Select("""
        SELECT DISTINCT 
            movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
            overview, release_date, runtime, director, actors, keywords, score,
            IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE title_x IS NOT NULL AND title_x <> ''
          AND genres_x IS NOT NULL AND genres_x <> ''
          AND genres_x != '(no genres listed)'
          AND (genres_x LIKE CONCAT('%', #{genreName}, '%') OR genres_y LIKE CONCAT('%', #{genreName}, '%'))
        ORDER BY score DESC
        LIMIT 16
    """)
    List<MovieDetail> getMoviesByGenreHighScore(@Param("genreName") String genreName);

    // 查看全部弹窗：全部分类电影，不重复 + 默认海报
    @Select("""
        SELECT DISTINCT 
            movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
            overview, release_date, runtime, director, actors, keywords, score,
            IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE title_x IS NOT NULL AND title_x <> ''
          AND genres_x IS NOT NULL AND genres_x <> ''
          AND genres_x != '(no genres listed)'
          AND (genres_x LIKE CONCAT('%', #{genreName}, '%') OR genres_y LIKE CONCAT('%', #{genreName}, '%'))
        ORDER BY score DESC
    """)
    List<MovieDetail> getAllMoviesHighScore(@Param("genreName") String genreName);

    // 拆分分类标签
    @Select("""
        SELECT DISTINCT TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(genres_x, ',', numbers.n), ',', -1)) AS single_genre
        FROM (
            SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
        ) numbers
        JOIN movie_detail
          ON CHAR_LENGTH(genres_x) - CHAR_LENGTH(REPLACE(genres_x, ',', '')) >= numbers.n - 1
        WHERE genres_x IS NOT NULL
          AND genres_x <> ''
          AND genres_x != '(no genres listed)'
        ORDER BY single_genre
    """)
    List<String> getAllGenreList();

}