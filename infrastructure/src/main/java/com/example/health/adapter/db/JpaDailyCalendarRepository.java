package com.example.health.adapter.db;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaDailyCalendarRepository extends JpaRepository<DailyCalendarEntity, String> {
}
