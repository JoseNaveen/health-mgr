package com.example.health.adapter.db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "daily_calendar_events")
public class DailyCalendarEntity {

    @Id
    private String id; // format: userId:yyyy-MM-dd

    @JdbcTypeCode(SqlTypes.JSON)
    private String eventsJson;

    public DailyCalendarEntity() {
    }

    public DailyCalendarEntity(String id, String eventsJson) {
        this.id = id;
        this.eventsJson = eventsJson;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEventsJson() {
        return eventsJson;
    }

    public void setEventsJson(String eventsJson) {
        this.eventsJson = eventsJson;
    }

    @Override
    public String toString() {
        return "DailyCalendarEntity{" +
                "id='" + id + '\'' +
                ", eventsJson='" + eventsJson + '\'' +
                '}';
    }
}
