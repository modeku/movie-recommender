package org.example.entity;

import java.util.List;

public class UserProfile {
    private List<String> genres;
    private List<String> actors;
    private List<String> keywords;
    private List<String> directors;
    private List<String> searchKeywords;

    public List<String> getGenres() { return genres; }
    public void setGenres(List<String> genres) { this.genres = genres; }
    public List<String> getActors() { return actors; }
    public void setActors(List<String> actors) { this.actors = actors; }
    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
    public List<String> getDirectors() { return directors; }
    public void setDirectors(List<String> directors) { this.directors = directors; }

    // 自动生成 get + set 方法
    public List<String> getSearchKeywords() {
        return searchKeywords;
    }
    public void setSearchKeywords(List<String> searchKeywords) {
        this.searchKeywords = searchKeywords;
    }
}