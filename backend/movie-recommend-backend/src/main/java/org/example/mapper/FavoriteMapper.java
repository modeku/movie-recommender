package org.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface FavoriteMapper {

    // 添加收藏
    @Insert("INSERT INTO user_favorite(userId, movieId) VALUES(#{userId}, #{movieId})")
    int addFavorite(Integer userId, Integer movieId);

    // 取消收藏
    @Delete("DELETE FROM user_favorite WHERE userId=#{userId} AND movieId=#{movieId}")
    int deleteFavorite(Integer userId, Integer movieId);

    // 查询是否已收藏
    @Select("SELECT COUNT(*) FROM user_favorite WHERE userId=#{userId} AND movieId=#{movieId}")
    int isFavorite(Integer userId, Integer movieId);

    @Select("""
        SELECT uf.movieId, uf.createTime AS collectTime, 
               m.title_x, m.genres_x, m.tmdbId, m.score
        FROM user_favorite uf
        LEFT JOIN movie_detail m ON uf.movieId = m.movieId
        WHERE uf.userId = #{userId}
        ORDER BY uf.createTime DESC
    """)
    List<Map<String, Object>> getMyFavorites(Integer userId);

    // 获取用户收藏的所有电影 ID（给推荐系统使用）
    @Select("SELECT movieId FROM user_favorite WHERE userId = #{userId}")
    List<Integer> getFavoriteMovieIdsByUserId(Integer userId);

}