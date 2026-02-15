package com.example.app.adapter.web.mapper;

import com.example.health.api.model.CreateIllnessEventRequest;
import com.example.health.api.model.DailyEventSummary;
import com.example.health.api.model.IllnessEventResponse;
import com.example.health.api.model.SymptomDto;
import com.example.health.api.model.TriggerDto;
import com.example.health.domain.IllnessEvent;
import com.example.health.domain.IllnessType;
import com.example.health.domain.Symptom;
import com.example.health.domain.Trigger;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring", collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface IllnessEventMapper {

    default IllnessEvent toDomain(CreateIllnessEventRequest request) {
        if (request == null) {
            return null;
        }
        IllnessEvent event = new IllnessEvent(
                map(request.getType()),
                map(request.getStartTime()));
        updateDomainFromRequest(event, request);
        return event;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "notes", ignore = true)
    @Mapping(target = "endTime", source = "endTime")
    @Mapping(target = "severity", source = "painSeverity")
    void updateDomainFromRequest(@org.mapstruct.MappingTarget IllnessEvent event, CreateIllnessEventRequest request);

    @Mapping(target = "painSeverity", source = "severity")
    @Mapping(target = "durationMinutes", expression = "java(calculateDuration(event))")
    @Mapping(target = "type", expression = "java(event.getType().name())")
    IllnessEventResponse toResponse(IllnessEvent event);

    @Mapping(target = "eventType", expression = "java(com.example.health.api.model.DailyEventSummary.EventTypeEnum.valueOf(summary.getType().name()))")
    @Mapping(target = "startTime", source = "startTime")
    @Mapping(target = "endTime", source = "endTime")
    DailyEventSummary toDailyEventSummaryDto(com.example.health.domain.DailyEventSummary summary);

    // Sub-mappers
    SymptomDto toSymptomDto(Symptom symptom);

    @Mapping(target = "description", ignore = true)
    Symptom toSymptom(SymptomDto dto);

    TriggerDto toTriggerDto(Trigger trigger);

    Trigger toTrigger(TriggerDto dto);

    // Metadata mappings
    com.example.health.domain.WeatherContext toWeatherContext(com.example.health.api.model.WeatherContextDto dto);

    com.example.health.api.model.WeatherContextDto toWeatherContextDto(
            com.example.health.domain.WeatherContext context);

    com.example.health.domain.DeviceContext toDeviceContext(com.example.health.api.model.DeviceContextDto dto);

    com.example.health.api.model.DeviceContextDto toDeviceContextDto(com.example.health.domain.DeviceContext context);

    // Type conversions
    default LocalDateTime map(OffsetDateTime value) {
        return value == null ? null : value.toLocalDateTime();
    }

    default OffsetDateTime map(LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

    // Explicit mapping for Enum
    default IllnessType map(CreateIllnessEventRequest.TypeEnum value) {
        return value == null ? null : IllnessType.valueOf(value.name());
    }

    default Long calculateDuration(IllnessEvent event) {
        if (event.getStartTime() == null || event.getEndTime() == null) {
            return null;
        }
        return Duration.between(event.getStartTime(), event.getEndTime()).toMinutes();
    }
}
