package org.example.controller;

import org.example.entity.Movie;
import org.example.entity.RecommendResult;
import org.example.entity.UserBrowseHistory;
import org.example.entity.UserProfile;
import org.example.mapper.SearchHistoryMapper;
import org.example.mapper.UserBrowseHistoryMapper;
import org.example.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    @Autowired
    private SearchHistoryMapper searchHistoryMapper;

    @Autowired
    private UserBrowseHistoryMapper userBrowseHistoryMapper;

    // 获取用户推荐
    @GetMapping("/user")
    public RecommendResult getUserRecommend(@RequestParam(defaultValue = "1") Integer userId) {
        return recommendService.getRecommendForUser(userId);
    }

    // 获取用户画像
    @GetMapping("/profile")
    public UserProfile getUserProfile(@RequestParam(defaultValue = "1") Integer userId) {
        return recommendService.buildUserProfile(userId);
    }

    // 搜索记录保存
    @GetMapping("/search")
    public String search(
            @RequestParam Integer userId,
            @RequestParam String keyword) {
        searchHistoryMapper.insertSearch(userId, keyword);
        return "ok";
    }

    // 浏览记录保存
    @PostMapping("/browse")
    public String browse(
            @RequestParam Integer userId,
            @RequestParam Integer movieId) {
        UserBrowseHistory history = new UserBrowseHistory();
        history.setUserId(userId);
        history.setMovieId(movieId);
        userBrowseHistoryMapper.insert(history);
        return "ok";
    }

    // ========== 新增：推荐反馈接口 ==========
    @PostMapping("/feedback")
    public String feedback(@RequestParam Long userId,
                           @RequestParam Long movieId,
                           @RequestParam String action,
                           @RequestParam(required = false) String type,
                           @RequestParam(required = false) Double matchScore) {
        recommendService.saveFeedback(userId, movieId, action, type, matchScore);
        return "ok";
    }

    @GetMapping("/hot")
    public List<Movie> getHot() {
        return recommendService.hotMovies();
    }

    @GetMapping("/similar")
    public List<Movie> getSimilar(@RequestParam Integer userId) {
        return recommendService.recByLastView(userId);
    }

    @GetMapping("/favorite")
    public List<Movie> getFavorite(@RequestParam Integer userId) {
        return recommendService.recByFavorite(userId);
    }
}