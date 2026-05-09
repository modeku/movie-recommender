package org.example.entity;

import java.util.List;

public class RecommendResult {

    // 用户画像
    private List<String> profile;
    private List<String> actors;
    private List<String> directors;
    private List<String> keywords;
    private List<String> searchKeywords;

    // 推荐模块
    private List<Movie> movies;
    private List<Movie> similar;
    private List<Movie> hot;
    private List<Movie> favorite;

    // 其他信息
    private String lastMovieName;
    private List<List<String>> reasons;

    // GETTER SETTER 全部补齐
    public List<String> getProfile() {
        return profile;
    }

    public void setProfile(List<String> profile) {
        this.profile = profile;
    }

    public List<String> getActors() {
        return actors;
    }

    public void setActors(List<String> actors) {
        this.actors = actors;
    }

    public List<String> getDirectors() {
        return directors;
    }

    public void setDirectors(List<String> directors) {
        this.directors = directors;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public List<String> getSearchKeywords() {
        return searchKeywords;
    }

    public void setSearchKeywords(List<String> searchKeywords) {
        this.searchKeywords = searchKeywords;
    }

    public List<Movie> getMovies() {
        return movies;
    }

    public void setMovies(List<Movie> movies) {
        this.movies = movies;
    }

    public List<Movie> getSimilar() {
        return similar;
    }

    public void setSimilar(List<Movie> similar) {
        this.similar = similar;
    }

    public List<Movie> getHot() {
        return hot;
    }

    public void setHot(List<Movie> hot) {
        this.hot = hot;
    }

    public List<Movie> getFavorite() {
        return favorite;
    }

    public void setFavorite(List<Movie> favorite) {
        this.favorite = favorite;
    }

    public String getLastMovieName() {
        return lastMovieName;
    }

    public void setLastMovieName(String lastMovieName) {
        this.lastMovieName = lastMovieName;
    }

    public List<List<String>> getReasons() {
        return reasons;
    }

    public void setReasons(List<List<String>> reasons) {
        this.reasons = reasons;
    }
}