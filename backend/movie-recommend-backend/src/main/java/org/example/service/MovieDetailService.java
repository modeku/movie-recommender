package org.example.service;

import jakarta.annotation.Resource;
import org.example.entity.MovieDetail;
import org.example.mapper.MovieDetailMapper;
import org.springframework.stereotype.Service;

@Service
public class MovieDetailService {

    @Resource
    private MovieDetailMapper movieDetailMapper;

    public MovieDetail getMovieDetail(Integer movieId) {
        return movieDetailMapper.getMovieById(movieId);
    }
}