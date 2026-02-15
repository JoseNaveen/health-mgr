package com.example.health.domain;

public class Symptom {
    private String name;
    private String description;
    private int severity; // 1-10 scale for this specific symptom

    public Symptom(String name, String description, int severity) {
        this.name = name;
        this.description = description;
        this.severity = severity;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getSeverity() {
        return severity;
    }
}
