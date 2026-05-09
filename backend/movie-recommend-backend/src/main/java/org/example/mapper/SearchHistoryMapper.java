package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface SearchHistoryMapper {

    // 插入用户搜索记录
    @Insert("INSERT INTO user_search_history(user_id, keyword, search_time) " +
            "VALUES(#{userId}, #{keyword}, NOW())")
    void insertSearch(@Param("userId") Integer userId, @Param("keyword") String keyword);

    // 查询用户最近搜索关键词（加上 @Select 查询！）
    @Select("SELECT keyword FROM user_search_history WHERE user_id = #{userId} ORDER BY search_time DESC")
    List<String> getRecentSearchWord(@Param("userId") Integer userId);
}