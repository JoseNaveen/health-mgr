package com.example.health.adapter.db;

import com.example.health.domain.IllnessEvent;
import com.example.health.port.IllnessEventRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class IllnessEventRepositoryImpl implements IllnessEventRepository {

    private final JpaIllnessEventRepository jpaRepository;
    private final IllnessEventEntityMapper mapper;

    public IllnessEventRepositoryImpl(JpaIllnessEventRepository jpaRepository, IllnessEventEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public void save(IllnessEvent event) {
        IllnessEventEntity entity = mapper.toEntity(event);
        jpaRepository.save(entity);
    }

    @Override
    public java.util.Optional<IllnessEvent> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    private WeatherEmbeddable toWeatherEmbeddable(com.example.health.domain.WeatherContext context) {
        // Mapper handles this now, keeping for backward compatibility if manual mapping
        // is preferred in Mapper
        // But better to remove manual methods and rely on Mapper.
        // For now, removing manual methods as Mapper does it.
        return null;
    }

    private DeviceEmbeddable toDeviceEmbeddable(com.example.health.domain.DeviceContext context) {
        return null;
    }

    @Override
    public List<IllnessEvent> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
