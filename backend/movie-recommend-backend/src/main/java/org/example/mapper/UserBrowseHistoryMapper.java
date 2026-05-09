package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.UserBrowseHistory;
import java.util.List;

public interface UserBrowseHistoryMapper {

    // 新增浏览记录（用户点电影详情时调用）
    @Insert("INSERT INTO user_browse_history(user_id, movie_id, browse_time) VALUES(#{userId}, #{movieId}, NOW())")
    int insert(UserBrowseHistory history);

    // 查询用户最近的浏览记录（取最新的一条）
    @Select("SELECT movie_id FROM user_browse_history WHERE user_id = #{userId} ORDER BY browse_time DESC LIMIT 1")
    Integer getLastViewedMovieId(@Param("userId") Integer userId);

    // 查询用户最近的N条浏览记录（构建用户画像用）
    @Select("SELECT movie_id FROM user_browse_history WHERE user_id = #{userId} ORDER BY browse_time DESC LIMIT #{limit}")
    List<Integer> getRecentBrowseIds(
            @Param("userId") Integer userId,
            @Param("limit") Integer limit
    );
}