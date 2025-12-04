package com.example.m_hikev2;

public class Observation {
    private long id;
    private long hikeId;
    private String observation;
    private String time;
    private String comments;

    public Observation(long hikeId, String observation, String time, String comments) {
        this.hikeId = hikeId;
        this.observation = observation;
        this.time = time;
        this.comments = comments;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getHikeId() { return hikeId; }
    public String getObservation() { return observation; }
    public String getTime() { return time; }
    public String getComments() { return comments; }
}