package org.example.service.impl;

import org.example.entity.MovieDetail;
import org.example.mapper.MovieSpecialMapper;
import org.example.service.MovieSpecialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MovieSpecialServiceImpl implements MovieSpecialService {

    @Autowired
    private MovieSpecialMapper movieSpecialMapper;

    @Override
    public List<MovieDetail> action() {
        return movieSpecialMapper.getActionSpecial();
    }

    @Override
    public List<MovieDetail> adventure() {
        return movieSpecialMapper.getAdventureSpecial();
    }

    @Override
    public List<MovieDetail> animation() {
        return movieSpecialMapper.getAnimationSpecial();
    }

    @Override
    public List<MovieDetail> comedy() {
        return movieSpecialMapper.getComedySpecial();
    }

    @Override
    public List<MovieDetail> crime() {
        return movieSpecialMapper.getCrimeSpecial();
    }

    @Override
    public List<MovieDetail> drama() {
        return movieSpecialMapper.getDramaSpecial();
    }

    @Override
    public List<MovieDetail> romance() {
        return movieSpecialMapper.getRomanceSpecial();
    }

    @Override
    public List<MovieDetail> sciFi() {
        return movieSpecialMapper.getSciFiSpecial();
    }

    @Override
    public List<MovieDetail> thrillerHorror() {
        return movieSpecialMapper.getThrillerHorrorSpecial();
    }

    @Override
    public List<MovieDetail> war() {
        return movieSpecialMapper.getWarSpecial();
    }
}