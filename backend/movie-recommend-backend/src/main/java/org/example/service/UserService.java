package org.example.service;

import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    // 注册
    public boolean register(String username, String password) {
        return userMapper.register(username, password) > 0;
    }

    // 登录
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) return null;
        if (!user.getPassword().equals(password)) return null;
        return user;
    }
}