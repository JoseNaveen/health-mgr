package com.example.health.domain;

public class Trigger {
    private String name;
    private String category; // e.g., "Diet", "Weather", "Stress"

    public Trigger(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }
}
