package org.example.controller;

import org.example.entity.MovieDetail;
import org.example.mapper.GenreMapper;
import org.example.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@CrossOrigin
@RestController
public class GenreController {

    @Autowired
    private GenreService genreService;

    @Autowired
    private GenreMapper genreMapper;

    // 对外暴露分类接口：前端切换分类调用
    @GetMapping("/genre/{genre}")
    public List<MovieDetail> getByGenre(@PathVariable String genre) {
        return genreService.getHighScoreMoviesByGenre(genre);
    }

    // 新增：查看全部 → 拿所有数据
    @GetMapping("/genre/all/{genre}")
    public List<MovieDetail> getAllByGenre(@PathVariable String genre) {
        return genreMapper.getAllMoviesHighScore(genre);
    }

    // 全部分类列表接口
    @GetMapping("/genre/list")
    public List<String> genreList() {
        return genreMapper.getAllGenreList();
    }
}