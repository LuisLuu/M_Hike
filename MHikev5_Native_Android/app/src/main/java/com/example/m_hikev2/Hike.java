package com.example.m_hikev2;

public class Hike {
    private long id;
    private final String name;
    private final String location;
    private final String date;
    private final String parking;
    private final double length;
    private final String difficulty;
    private final String description;
    private final int rating;
    private final String signal;
    private final String fishing;
    private final String animals;
    private final String stream;
    private final String imageUri;

    public Hike(String name, String location, String date, String parking,
                double length, String difficulty, String description,
                int rating, String signal, String fishing,
                String animals, String stream, String imageUri) {
        this.name = name;
        this.location = location;
        this.date = date;
        this.parking = parking;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.rating = rating;
        this.signal = signal;
        this.fishing = fishing;
        this.animals = animals;
        this.stream = stream;
        this.imageUri = imageUri;
    }

    // Getters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getParking() { return parking; }
    public double getLength() { return length; }
    public String getDifficulty() { return difficulty; }
    public String getDescription() { return description; }
    public int getRating() { return rating; }
    public String getSignal() { return signal; }
    public String getFishing() { return fishing; }
    public String getAnimals() { return animals; }
    public String getStream() { return stream; }
    public String getImageUri() { return imageUri; }
}