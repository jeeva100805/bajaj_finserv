package com.quiz.model;

/**
 * Represents a single quiz score event.
 */
public class Event {
    private String roundId;
    private String participant;
    private int score;

    public Event(String roundId, String participant, int score) {
        this.roundId = roundId;
        this.participant = participant;
        this.score = score;
    }

    public String getRoundId() {
        return roundId;
    }

    public String getParticipant() {
        return participant;
    }

    public int getScore() {
        return score;
    }

    /**
     * Unique key for deduplication: roundId + participant.
     */
    public String getUniqueKey() {
        return roundId + "|" + participant;
    }
}
