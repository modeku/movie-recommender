package org.example.controller;

import org.example.entity.Movie;
import org.example.service.MovieService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@RestController
@CrossOrigin
public class MovieController {

    @Autowired
    private MovieService movieService;

    @GetMapping("/api/home/movies")
    public List<Movie> getHomeMovies() {
        return movieService.getHomeMovies();
    }

    // 随机换一批电影
    @GetMapping("/api/home/random")
    public List<Movie> getRandomHomeMovies() {
        return movieService.getRandomHomeMovies();
    }
}