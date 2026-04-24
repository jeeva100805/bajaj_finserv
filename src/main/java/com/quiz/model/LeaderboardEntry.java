package com.quiz.model;

/**
 * Represents an entry in the final leaderboard.
 */
public class LeaderboardEntry {
    private String participant;
    private int totalScore;

    public LeaderboardEntry(String participant, int totalScore) {
        this.participant = participant;
        this.totalScore = totalScore;
    }

    public String getParticipant() {
        return participant;
    }

    public int getTotalScore() {
        return totalScore;
    }
}
