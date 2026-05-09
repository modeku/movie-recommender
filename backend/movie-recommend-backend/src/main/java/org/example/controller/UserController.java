package org.example.controller;

import net.coobird.thumbnailator.Thumbnails;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // ====================== 登录 ======================
    @PostMapping("/login")
    public Object login(@RequestBody User user) {
        User found = userMapper.findByUsername(user.getUsername());

        if (found == null) {
            return "fail";
        }

        if (found.getPassword().equals(user.getPassword())) {
            return found;
        } else {
            return "fail";
        }
    }

    // ====================== 注册 ======================
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        User exist = userMapper.findByUsername(user.getUsername());
        if (exist != null) {
            return "exist";
        }
        userMapper.register(user.getUsername(), user.getPassword());
        return "success";
    }

    // ====================== 上传头像 ======================
    @PostMapping("/uploadAvatar")
    public String uploadAvatar(
            @RequestParam("userId") Integer userId,
            @RequestParam("avatarFile") MultipartFile avatarFile
    ) throws IOException {
        if (avatarFile.isEmpty()) {
            return "error";
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        Thumbnails.of(avatarFile.getInputStream())
                .size(120, 120)       // 压缩到 120x120
                .keepAspectRatio(true)
                .outputFormat("jpg")  // 统一转 JPG，体积比 PNG
                .outputQuality(0.5)   // 降低画质，大幅减少 Base64 长度
                .toOutputStream(baos);

        // 转 Base64
        String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
        String avatarBase64 = "data:image/jpeg;base64," + base64;

        // 存库
        userMapper.updateAvatar(userId, avatarBase64);

        return avatarBase64;
    }

    // ====================== 获取头像 ======================
    @GetMapping("/getAvatar")
    public String getAvatar(@RequestParam("userId") Integer userId) {
        return userMapper.getAvatar(userId);
    }
}