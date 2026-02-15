package com.example.app.adapter.web;

import com.example.app.adapter.web.mapper.IllnessEventMapper;
import com.example.health.api.model.DailyEventSummary;
import com.example.health.service.IllnessService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/calendar")
public class CalendarSummaryController {

    private final IllnessService illnessService;
    private final IllnessEventMapper mapper;

    public CalendarSummaryController(IllnessService illnessService, IllnessEventMapper mapper) {
        this.illnessService = illnessService;
        this.mapper = mapper;
    }

    @GetMapping("/summary")
    public ResponseEntity<List<DailyEventSummary>> getDailySummary(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {

        String userId = authentication.getName();

        List<DailyEventSummary> summaries = illnessService.getDailySummary(userId, date).stream()
                .map(mapper::toDailyEventSummaryDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/summary/range")
    public ResponseEntity<List<DailyEventSummary>> getDailySummaryRange(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {

        String userId = authentication.getName();

        List<DailyEventSummary> summaries = illnessService.getDailySummaryRange(userId, startDate, endDate).stream()
                .map(mapper::toDailyEventSummaryDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(summaries);
    }
}
