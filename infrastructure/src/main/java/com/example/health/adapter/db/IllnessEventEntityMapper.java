package com.example.health.adapter.db;

import com.example.health.domain.IllnessEvent;
import com.example.health.domain.IllnessType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;

@Mapper(componentModel = "spring")
public interface IllnessEventEntityMapper {

    @Mapping(target = "weather", source = "weatherContext")
    @Mapping(target = "device", source = "deviceContext")
    IllnessEventEntity toEntity(IllnessEvent domain);

    @Mapping(target = "weatherContext", source = "weather")
    @Mapping(target = "deviceContext", source = "device")
    @Mapping(target = "symptoms", ignore = true) // TODO: Implement symptom mapping
    @Mapping(target = "triggers", ignore = true) // TODO: Implement trigger mapping
    IllnessEvent toDomain(IllnessEventEntity entity);
}
