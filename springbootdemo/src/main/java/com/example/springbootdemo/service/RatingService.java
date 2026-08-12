package com.example.springbootdemo.service;

public interface RatingService {

    record EloResult(int newWinnerRating, int newLoserRating) {}

    /** Standard Elo update for an actual solve (full ACCEPTED submission). K=32. */
    EloResult computeDuel(int winnerRating, int loserRating);

    /**
     * Reduced-stakes Elo update for a match resolved by test-pass percentage rather than a full
     * solve (nobody got ACCEPTED before time ran out) — half the K-factor of a real solve, so
     * winning "on points" moves rating less than actually solving the problem.
     */
    EloResult computePartialDuel(int winnerRating, int loserRating);
}
