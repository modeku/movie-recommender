package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.MovieDetail;

@Mapper
public interface MovieDetailMapper {

    // 自带默认海报 + 字段完全匹配数据库
    @Select("""
        SELECT 
            movieId,
            imdbId,
            tmdbId,
            title_x,
            genres_x,
            title_y,
            genres_y,
            overview,
            release_date,
            runtime,
            director,
            actors,
            keywords,
            score,
            IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail 
        WHERE movieId = #{movieId} 
        LIMIT 1
    """)
    MovieDetail getMovieById(Integer movieId);
}