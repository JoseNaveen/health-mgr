package com.example.health.service;

import com.example.health.domain.DailyEventSummary;
import com.example.health.domain.IllnessEvent;
import com.example.health.port.CalendarRepository;
import com.example.health.port.IllnessEventRepository;
import java.time.LocalDate;
import java.util.List;

public class IllnessService {
    private final IllnessEventRepository repository;
    private final CalendarRepository calendarRepository;

    public IllnessService(IllnessEventRepository repository, CalendarRepository calendarRepository) {
        this.repository = repository;
        this.calendarRepository = calendarRepository;
    }

    public void logEvent(IllnessEvent event) {
        repository.save(event);
        syncToCalendar(event);
    }

    public void updateEvent(String id, String userId, IllnessEvent updates) {
        IllnessEvent existingEvent = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with ID: " + id));

        // Authorization check
        if (!existingEvent.getUserId().equals(userId)) {
            throw new SecurityException("User not authorized to update this event");
        }

        // Apply updates
        existingEvent.setNotes(updates.getNotes());
        existingEvent.setSeverity(updates.getSeverity());
        existingEvent.setEndTime(updates.getEndTime());
        // Note: Start time and Type are usually immutable or key fields, but can be
        // updated if needed.
        // For now, let's assume they can be updated if provided in the 'updates' object
        // which comes from a full PUT request.
        // However, 'updates' here is a new object from the mapper.
        // We should copy fields.

        // Actually, since it's a PUT, we are replacing the resource state.
        // But we must preserve the ID and UserID (and creation time/publish time if
        // immutable).

        // Better approach for PUT:
        // Reuse the 'updates' object but set the ID and UserID to match the
        // existing/path values.
        updates.setUserId(userId);
        // updates.setId(id); // ID in domain is final/private set?
        // Domain ID is set in constructor. We need a way to force it or copy to
        // existing.
        // Let's copy from updates to existing to preserve the object identity?
        // Or simply repository.save(updates) but ensure ID is correct?
        // domain object 'updates' has a random ID from constructor.

        // Strategy: Copy fields from 'updates' to 'existingEvent'
        existingEvent.setNotes(updates.getNotes());
        existingEvent.setSeverity(updates.getSeverity());
        existingEvent.setEndTime(updates.getEndTime());
        // existingEvent.setStartTime(updates.getStartTime()); // No setter for
        // startTime currently?
        // existingEvent.setType(updates.getType()); // No setter for type?

        // Check getters/setters in IllnessEvent.
        // If immutable, we might need to recreate.

        // Let's check IllnessEvent source first to see if setters exist for all fields.
        // If not, we might need to add them or use a different strategy.

        repository.save(existingEvent);
        syncToCalendar(existingEvent); // Re-sync calendar
    }

    private void syncToCalendar(IllnessEvent event) {
        LocalDate startDate = event.getStartTime().toLocalDate();
        LocalDate endDate = event.getEndTime() != null ? event.getEndTime().toLocalDate() : startDate;

        // Enforce user context
        String userId = event.getUserId();
        if (userId == null || userId.trim().isEmpty()) {
            throw new com.example.health.domain.exception.MissingUserContextException(
                    "User ID is required for logging events.");
        }

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            DailyEventSummary summary = new DailyEventSummary(
                    event.getId(),
                    event.getType(),
                    event.getSeverity(),
                    event.getStartTime(),
                    event.getEndTime());
            calendarRepository.addEventToDay(userId, current, summary);
            current = current.plusDays(1);
        }
    }

    public List<IllnessEvent> getAllEvents() {
        return repository.findAll();
    }

    public List<DailyEventSummary> getDailySummary(String userId, LocalDate date) {
        return calendarRepository.getEventsForDay(userId, date);
    }

    public List<DailyEventSummary> getDailySummaryRange(String userId, LocalDate startDate, LocalDate endDate) {
        return calendarRepository.getEventsForDateRange(userId, startDate, endDate);
    }
}
