package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.entity.RecommendFeedback;
import java.util.List;

@Mapper
public interface RecommendFeedbackMapper {

    @Insert("INSERT INTO recommend_feedback (user_id, movie_id, action, recommend_type, match_score) " +
            "VALUES (#{userId}, #{movieId}, #{action}, #{recommendType}, #{matchScore})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RecommendFeedback feedback);

    @Select("SELECT * FROM recommend_feedback WHERE user_id = #{userId} AND create_time > DATE_SUB(NOW(), INTERVAL #{days} DAY)")
    List<RecommendFeedback> getRecentByUserId(@Param("userId") Long userId, @Param("days") int days);
}