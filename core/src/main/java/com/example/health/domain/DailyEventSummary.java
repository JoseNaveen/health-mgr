package com.example.health.domain;

import java.time.LocalDateTime;

public class DailyEventSummary {
    private String eventId;
    private IllnessType type;
    private int severity;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public DailyEventSummary(String eventId, IllnessType type, int severity, LocalDateTime startTime,
            LocalDateTime endTime) {
        this.eventId = eventId;
        this.type = type;
        this.severity = severity;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters
    public String getEventId() {
        return eventId;
    }

    public IllnessType getType() {
        return type;
    }

    public int getSeverity() {
        return severity;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}
