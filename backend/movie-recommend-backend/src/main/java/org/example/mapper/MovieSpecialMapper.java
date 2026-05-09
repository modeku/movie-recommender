package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.MovieDetail;
import java.util.List;

@Mapper
public interface MovieSpecialMapper {

    // 1. 肾上腺素拉满,动作大片
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Action', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getActionSpecial();

    // 2. 奔赴奇幻世界,冒险旅程
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Adventure', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getAdventureSpecial();

    // 3. 治愈所有不开心,动画时光机
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Animation', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getAnimationSpecial();

    // 4. 快乐无限续杯,爆笑喜剧专场
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Comedy', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getComedySpecial();

    // 5. 全程高能反转,犯罪悬疑档案
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Crime', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getCrimeSpecial();

    // 6. 直戳内心深处,高分剧情精选
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Drama', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getDramaSpecial();

    // 7. 心动信号满格,浪漫爱情电影
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Romance', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getRomanceSpecial();

    // 8. 星际科幻狂潮,硬核未来大片
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Sci-Fi', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getSciFiSpecial();

    // 9. 深夜慎入系列,惊悚恐怖专场
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'Thriller', '%') OR genres_x LIKE CONCAT('%', 'Horror', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getThrillerHorrorSpecial();

    // 10. 英雄永不落幕,战争史诗典藏
    @Select("""
        SELECT movieId, imdbId, tmdbId, title_x, genres_x, title_y, genres_y,
               overview, release_date, runtime, director, actors, keywords, score,
               IFNULL(poster, '/images/default-poster.jpg') AS poster
        FROM movie_detail
        WHERE genres_x LIKE CONCAT('%', 'War', '%')
        ORDER BY score DESC LIMIT 14
    """)
    List<MovieDetail> getWarSpecial();
}