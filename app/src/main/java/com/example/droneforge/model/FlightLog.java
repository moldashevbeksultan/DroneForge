package com.example.droneforge.model;

public class FlightLog {

    private long id;
    private long buildId;
    private String pilotName;
    private int score;
    private String playedAt;

    public FlightLog() {
    }

    public FlightLog(long id, long buildId, String pilotName, int score, String playedAt) {
        this.id = id;
        this.buildId = buildId;
        this.pilotName = pilotName;
        this.score = score;
        this.playedAt = playedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getBuildId() {
        return buildId;
    }

    public void setBuildId(long buildId) {
        this.buildId = buildId;
    }

    public String getPilotName() {
        return pilotName;
    }

    public void setPilotName(String pilotName) {
        this.pilotName = pilotName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(String playedAt) {
        this.playedAt = playedAt;
    }
}
