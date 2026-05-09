package org.example.service;

import org.example.entity.UserBrowseHistory;
import org.example.mapper.UserBrowseHistoryMapper;
import org.example.mapper.UserMapper;
import org.springframework.stereotype.Service;
import java.util.List; // ✅ 关键导入

@Service
public class UserBrowseHistoryService {

    private final UserBrowseHistoryMapper browseHistoryMapper;
    private final UserMapper userMapper;

    public UserBrowseHistoryService(UserBrowseHistoryMapper browseHistoryMapper,
                                    UserMapper userMapper) {
        this.browseHistoryMapper = browseHistoryMapper;
        this.userMapper = userMapper;
    }

    public void addBrowseRecord(Integer userId, Integer movieId) {
        UserBrowseHistory history = new UserBrowseHistory();
        history.setUserId(userId);
        history.setMovieId(movieId);
        browseHistoryMapper.insert(history);

        // 关键：第一次浏览后，标记用户为老用户
        userMapper.markAsOldUser(userId);
    }

    public List<Integer> getRecentBrowseIds(Integer userId, int limit) {
        return browseHistoryMapper.getRecentBrowseIds(userId, limit);
    }

    public Integer getLastViewedMovieId(Integer userId) {
        return browseHistoryMapper.getLastViewedMovieId(userId);
    }
}