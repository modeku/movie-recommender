package org.example.service;

import org.example.entity.MovieDetail;
import org.example.mapper.GenreMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GenreService {

    @Autowired
    private GenreMapper genreMapper;

    // 根据分类获取高分推荐
    public List<MovieDetail> getHighScoreMoviesByGenre(String genre) {
        return genreMapper.getMoviesByGenreHighScore(genre);
    }

    // 全局高分榜单（默认初始 Drama 分类）
    public List<MovieDetail> getGlobalHighScoreRank() {
        String defaultGenre = "Drama";
        return genreMapper.getAllMoviesHighScore(defaultGenre);
    }

    // 获取全部分类
    public List<String> getAllUniqueGenres() {
        return genreMapper.getAllGenreList();
    }
}