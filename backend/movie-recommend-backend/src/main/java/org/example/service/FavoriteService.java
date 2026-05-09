package org.example.service;

import org.example.mapper.FavoriteMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;

    public FavoriteService(FavoriteMapper favoriteMapper) {
        this.favoriteMapper = favoriteMapper;
    }

    // 添加收藏
    public boolean add(Integer userId, Integer movieId) {
        return favoriteMapper.addFavorite(userId, movieId) > 0;
    }

    // 取消收藏
    public boolean delete(Integer userId, Integer movieId) {
        return favoriteMapper.deleteFavorite(userId, movieId) > 0;
    }

    // 是否收藏
    public boolean isFavorited(Integer userId, Integer movieId) {
        return favoriteMapper.isFavorite(userId, movieId) > 0;
    }
    // 返回真实数据
    public List<Map<String, Object>> getMyFavorites(Integer userId) {
        return favoriteMapper.getMyFavorites(userId);
    }
}