package org.example.service;

import org.example.entity.MovieDetail;
import java.util.List;

public interface SearchService {
    List<MovieDetail> searchAllMovies(String keyword);
}