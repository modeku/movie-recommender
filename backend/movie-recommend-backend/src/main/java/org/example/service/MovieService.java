package org.example.service;

import org.example.entity.Movie;
import org.example.mapper.MovieMapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieMapper movieMapper;

    public List<Movie> getHomeMovies() {
        return movieMapper.getHomeMovies();
    }

    // 随机获取12部电影（换一批功能）
    public List<Movie> getRandomHomeMovies() {
        return movieMapper.getRandomHomeMovies();
    }
}