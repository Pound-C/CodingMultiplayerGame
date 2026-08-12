package com.example.springbootdemo.service;

public interface RatingService {

    record EloResult(int newWinnerRating, int newLoserRating) {}

    /** Standard Elo update for a decisive 2-player result. K=32 for duels. */
    EloResult computeDuel(int winnerRating, int loserRating);
}
