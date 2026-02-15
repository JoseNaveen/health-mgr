package com.example.health.adapter.db;

import com.example.health.domain.IllnessType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "illness_events")
public class IllnessEventEntity {

    @Id
    private String id; // Using UUID String

    @Enumerated(EnumType.STRING)
    private IllnessType type;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int severity;
    private String notes;
    private LocalDateTime eventPublishTime;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "temperature", column = @Column(name = "weather_temperature")),
            @AttributeOverride(name = "humidity", column = @Column(name = "weather_humidity")),
            @AttributeOverride(name = "pressure", column = @Column(name = "weather_pressure")),
            @AttributeOverride(name = "weatherCode", column = @Column(name = "weather_code"))
    })
    private WeatherEmbeddable weather;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "deviceType", column = @Column(name = "device_type")),
            @AttributeOverride(name = "operatingSystem", column = @Column(name = "device_os")),
            @AttributeOverride(name = "appVersion", column = @Column(name = "app_version"))
    })
    private DeviceEmbeddable device;

    private String timeZone;

    // For simplicity mapping symptoms/triggers as strings or simplified collections
    // could be better
    // But let's try to be closer to domain.
    // Since Symptom/Trigger are Value Objects (no ID), ElementCollection is
    // appropriate.

    // However, Symptom classes in domain have fields.
    // To map generic list of Symptoms:
    // We can use @ElementCollection with @Embeddable if we add @Embeddable to
    // Symptom/Trigger ?
    // Or we can just store them as Json for now?
    // Let's stick to ElementCollection with basic types or Map generic attributes.
    // Given the previous "Symptom" class had name, description, severity.

    // Let's assume we map them to a simple secondary table or just ignore for this
    // MVP step
    // to focus on the main event persistence first.
    // Or better, let's just make `Symptom` embeddable?
    // The Domain objects shouldn't necessarily be Embeddable (dirtying domain with
    // JPA annotations).
    // So we should map Domain Symptom -> Entity Symptom (Embeddable).

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public IllnessType getType() {
        return type;
    }

    public void setType(IllnessType type) {
        this.type = type;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getSeverity() {
        return severity;
    }

    public void setSeverity(int severity) {
        this.severity = severity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getEventPublishTime() {
        return eventPublishTime;
    }

    public void setEventPublishTime(LocalDateTime eventPublishTime) {
        this.eventPublishTime = eventPublishTime;
    }

    public WeatherEmbeddable getWeather() {
        return weather;
    }

    public void setWeather(WeatherEmbeddable weather) {
        this.weather = weather;
    }

    public DeviceEmbeddable getDevice() {
        return device;
    }

    public void setDevice(DeviceEmbeddable device) {
        this.device = device;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    @Override
    public String toString() {
        return "IllnessEventEntity{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", severity=" + severity +
                ", notes='" + notes + '\'' +
                '}';
    }
}
