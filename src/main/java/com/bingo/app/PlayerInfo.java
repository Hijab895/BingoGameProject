package com.bingo.app;

import javafx.scene.paint.Color;

public class PlayerInfo {
    private String name;
    private int points;
    private int trophies;
    private Color color;

    

    public PlayerInfo(String name, int points, int trophies, Color color) {
        this.name = name;
        this.points = points;
        this.trophies = trophies;
        this.color = color;
    }

    // getters & setters
    public String getName() { return name; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public int getTrophies() { return trophies; }
    public void setTrophies(int trophies) { this.trophies = trophies; }
    public Color getColor() { return color; }
}
