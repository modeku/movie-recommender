package org.example.service;

import org.example.entity.MovieDetail;
import java.util.List;

public interface MovieSpecialService {
    List<MovieDetail> action();
    List<MovieDetail> adventure();
    List<MovieDetail> animation();
    List<MovieDetail> comedy();
    List<MovieDetail> crime();
    List<MovieDetail> drama();
    List<MovieDetail> romance();
    List<MovieDetail> sciFi();
    List<MovieDetail> thrillerHorror();
    List<MovieDetail> war();
}