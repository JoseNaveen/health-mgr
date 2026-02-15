package com.example.health.port;

import com.example.health.domain.DailyEventSummary;
import java.time.LocalDate;

public interface CalendarRepository {
    void addEventToDay(String userId, LocalDate date, DailyEventSummary eventSummary);

    java.util.List<DailyEventSummary> getEventsForDay(String userId, LocalDate date);

    java.util.List<DailyEventSummary> getEventsForDateRange(String userId, LocalDate startDate, LocalDate endDate);
}
