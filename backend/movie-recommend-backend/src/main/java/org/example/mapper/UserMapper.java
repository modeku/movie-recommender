package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.entity.User;

@Mapper
public interface UserMapper {

    // 注册：添加用户
    @Insert("INSERT INTO user(username,password) VALUES(#{username},#{password})")
    int register(String username, String password);

    // 登录：根据用户名查询
    @Select("SELECT * FROM user WHERE username=#{username}")
    User findByUsername(String username);

    // ====================== 头像相关 ======================
    @Update("UPDATE user SET avatar = #{avatar} WHERE id = #{userId}")
    int updateAvatar(@Param("userId") Integer userId, @Param("avatar") String avatar);

    @Select("SELECT avatar FROM user WHERE id = #{userId}")
    String getAvatar(@Param("userId") Integer userId);

    // ====================== 新用户状态 ======================
    @Select("SELECT * FROM user WHERE id = #{userId}")
    User getUserById(@Param("userId") Integer userId);

    @Update("UPDATE user SET is_new_user = 0 WHERE id = #{userId}")
    void markAsOldUser(@Param("userId") Integer userId);

    // ====================== 通用更新新用户状态 ======================
    @Update("UPDATE user SET is_new_user = #{isNewUser} WHERE id = #{userId}")
    void updateNewUserStatus(@Param("userId") Integer userId, @Param("isNewUser") boolean isNewUser);
}