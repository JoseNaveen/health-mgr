package com.example.health.port;

import com.example.health.domain.IllnessEvent;
import java.util.List;

public interface IllnessEventRepository {
    void save(IllnessEvent event);

    List<IllnessEvent> findAll();

    java.util.Optional<IllnessEvent> findById(String id);
}
