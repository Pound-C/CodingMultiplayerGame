package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.service.RatingService;
import org.springframework.stereotype.Service;

@Service
public class RatingServiceImpl implements RatingService {

    private static final int K_DUEL = 32;

    @Override
    public EloResult computeDuel(int winnerRating, int loserRating) {
        double expectedWinner = 1.0 / (1.0 + Math.pow(10, (loserRating - winnerRating) / 400.0));
        double expectedLoser = 1.0 - expectedWinner;

        int newWinnerRating = winnerRating + (int) Math.round(K_DUEL * (1 - expectedWinner));
        int newLoserRating = loserRating + (int) Math.round(K_DUEL * (0 - expectedLoser));
        return new EloResult(newWinnerRating, newLoserRating);
    }
}
