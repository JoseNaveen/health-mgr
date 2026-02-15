package com.example.health.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class IllnessEvent {
    private String id;
    private IllnessType type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int severity; // Overall event severity 1-10
    private String notes;
    private String userId;
    private List<Symptom> symptoms;
    private List<Trigger> triggers;
    private LocalDateTime eventPublishTime;
    private String timeZone;
    private WeatherContext weatherContext;
    private DeviceContext deviceContext;

    // Default constructor for frameworks (MapStruct, Jackson, etc.)
    public IllnessEvent() {
    }

    public IllnessEvent(IllnessType type, LocalDateTime startTime) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.startTime = startTime;
        this.symptoms = new ArrayList<>();
        this.triggers = new ArrayList<>();
    }

    // Constructor for reconstruction
    public IllnessEvent(String id, IllnessType type, LocalDateTime startTime) {
        this.id = id;
        this.type = type;
        this.startTime = startTime;
        this.symptoms = new ArrayList<>();
        this.triggers = new ArrayList<>();
    }

    public void addSymptom(Symptom symptom) {
        this.symptoms.add(symptom);
    }

    public void addTrigger(Trigger trigger) {
        this.triggers.add(trigger);
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setSeverity(int severity) {
        this.severity = severity;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public IllnessType getType() {
        return type;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getSeverity() {
        return severity;
    }

    public String getNotes() {
        return notes;
    }

    public List<Symptom> getSymptoms() {
        return new ArrayList<>(symptoms);
    }

    public List<Trigger> getTriggers() {
        return new ArrayList<>(triggers);
    }

    public LocalDateTime getEventPublishTime() {
        return eventPublishTime;
    }

    public void setEventPublishTime(LocalDateTime eventPublishTime) {
        this.eventPublishTime = eventPublishTime;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public WeatherContext getWeatherContext() {
        return weatherContext;
    }

    public void setWeatherContext(WeatherContext weatherContext) {
        this.weatherContext = weatherContext;
    }

    public DeviceContext getDeviceContext() {
        return deviceContext;
    }

    public void setDeviceContext(DeviceContext deviceContext) {
        this.deviceContext = deviceContext;
    }
}
