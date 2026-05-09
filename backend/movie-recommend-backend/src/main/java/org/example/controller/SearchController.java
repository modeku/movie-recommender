package org.example.controller;

import org.example.entity.MovieDetail;
import org.example.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping("/search")
    public List<MovieDetail> search(@RequestParam(value = "kw", required = false) String kw) {
        if (kw == null || kw.trim().isEmpty()) {
            return List.of();
        }
        return searchService.searchAllMovies(kw.trim());
    }
}