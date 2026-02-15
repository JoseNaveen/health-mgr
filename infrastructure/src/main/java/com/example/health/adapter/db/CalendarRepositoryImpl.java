package com.example.health.adapter.db;

import com.example.health.domain.DailyEventSummary;
import com.example.health.port.CalendarRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule; // Make sure to configure ObjectMapper
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class CalendarRepositoryImpl implements CalendarRepository {

    private final JpaDailyCalendarRepository jpaRepository;
    private final ObjectMapper objectMapper;

    public CalendarRepositoryImpl(JpaDailyCalendarRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public java.util.List<DailyEventSummary> getEventsForDay(String userId, java.time.LocalDate date) {
        String id = userId + ":" + date.toString();
        Optional<DailyCalendarEntity> existing = jpaRepository.findById(id);

        if (existing.isPresent()) {
            try {
                return objectMapper.readValue(existing.get().getEventsJson(),
                        new TypeReference<List<DailyEventSummary>>() {
                        });
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to parse calendar events JSON", e);
            }
        }
        return new ArrayList<>();
    }

    @Override
    public java.util.List<DailyEventSummary> getEventsForDateRange(String userId, LocalDate startDate,
            LocalDate endDate) {
        // This is a naive implementation that iterates. Ideally, the JPA repository
        // should support range queries.
        // Assuming the ID format is "userId:date"
        List<DailyEventSummary> result = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            result.addAll(getEventsForDay(userId, current));
            current = current.plusDays(1);
        }
        return result;
    }

    @Override
    public void addEventToDay(String userId, LocalDate date, DailyEventSummary eventSummary) {
        String id = userId + ":" + date.toString();

        Optional<DailyCalendarEntity> existing = jpaRepository.findById(id);
        List<DailyEventSummary> events = new ArrayList<>();

        if (existing.isPresent()) {
            try {
                events = objectMapper.readValue(existing.get().getEventsJson(),
                        new TypeReference<List<DailyEventSummary>>() {
                        });
            } catch (JsonProcessingException e) {
                // handle error or log it. For now, we might reset or throw.
                throw new RuntimeException("Failed to parse calendar events JSON", e);
            }
        }

        events.add(eventSummary);

        try {
            String json = objectMapper.writeValueAsString(events);
            DailyCalendarEntity entity = new DailyCalendarEntity(id, json);
            jpaRepository.save(entity);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to write calendar events JSON", e);
        }
    }
}
