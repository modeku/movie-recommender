package org.example.controller;

import org.example.entity.UserBrowseHistory;
import org.example.mapper.UserBrowseHistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/browse")
public class BrowseController {

    @Autowired
    private UserBrowseHistoryMapper browseHistoryMapper;

    @PostMapping("/add")
    public void addBrowse(@RequestBody Map<String, Integer> params) {
        UserBrowseHistory history = new UserBrowseHistory();
        history.setUserId(params.get("userId"));
        history.setMovieId(params.get("movieId"));
        browseHistoryMapper.insert(history);
    }
}