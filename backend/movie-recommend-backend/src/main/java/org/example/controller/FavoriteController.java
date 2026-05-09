package org.example.controller;

import org.example.service.FavoriteService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // 添加 or 取消收藏
    @PostMapping("/add")
    public boolean add(@RequestBody FavoriteRequest request) {
        Integer userId = request.getUserId();
        Integer movieId = request.getMovieId();

        if (favoriteService.isFavorited(userId, movieId)) {
            favoriteService.delete(userId, movieId);
            return false;
        } else {
            favoriteService.add(userId, movieId);
            return true;
        }
    }

    // 查询是否已收藏
    @GetMapping("/check")
    public boolean check(Integer userId, Integer movieId) {
        return favoriteService.isFavorited(userId, movieId);
    }

    // 我的收藏接口
    @GetMapping("/myList")
    public List<Map<String, Object>> getMyFavorites(Integer userId) {
        return favoriteService.getMyFavorites(userId);
    }
}

// 接收参数用的简易类
class FavoriteRequest {
    private Integer userId;
    private Integer movieId;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getMovieId() { return movieId; }
    public void setMovieId(Integer movieId) { this.movieId = movieId; }
}