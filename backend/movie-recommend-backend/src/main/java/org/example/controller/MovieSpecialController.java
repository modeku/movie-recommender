package org.example.controller;

import org.example.entity.MovieDetail;
import org.example.service.MovieSpecialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/special")
public class MovieSpecialController {

    @Autowired
    private MovieSpecialService movieSpecialService;

    @GetMapping("/action")
    public List<MovieDetail> action() {
        return movieSpecialService.action();
    }

    @GetMapping("/adventure")
    public List<MovieDetail> adventure() {
        return movieSpecialService.adventure();
    }

    @GetMapping("/animation")
    public List<MovieDetail> animation() {
        return movieSpecialService.animation();
    }

    @GetMapping("/comedy")
    public List<MovieDetail> comedy() {
        return movieSpecialService.comedy();
    }

    @GetMapping("/crime")
    public List<MovieDetail> crime() {
        return movieSpecialService.crime();
    }

    @GetMapping("/drama")
    public List<MovieDetail> drama() {
        return movieSpecialService.drama();
    }

    @GetMapping("/romance")
    public List<MovieDetail> romance() {
        return movieSpecialService.romance();
    }

    @GetMapping("/sci-fi")
    public List<MovieDetail> sciFi() {
        return movieSpecialService.sciFi();
    }

    @GetMapping("/thriller-horror")
    public List<MovieDetail> thrillerHorror() {
        return movieSpecialService.thrillerHorror();
    }

    @GetMapping("/war")
    public List<MovieDetail> war() {
        return movieSpecialService.war();
    }
}