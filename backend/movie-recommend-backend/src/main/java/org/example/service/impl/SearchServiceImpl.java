package org.example.service.impl;

import org.example.entity.MovieDetail;
import org.example.mapper.SearchMapper;
import org.example.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private SearchMapper searchMapper;

    @Override
    public List<MovieDetail> searchAllMovies(String keyword) {
        // 关键词为空 直接返回空列表
        if(keyword == null || keyword.trim().isEmpty()){
            return List.of();
        }
        return searchMapper.searchAllMovies(keyword.trim());
    }
}