package org.example.controller;

import jakarta.annotation.Resource;
import org.example.entity.MovieDetail;
import org.example.service.MovieDetailService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movie")
@CrossOrigin
public class MovieDetailController {

    @Resource
    private MovieDetailService movieDetailService;

    // 精准匹配 /movie/detail/1
    @GetMapping("/detail/{movieId}")
    public MovieDetail getMovieDetail(@PathVariable Integer movieId) {
        return movieDetailService.getMovieDetail(movieId);
    }
}