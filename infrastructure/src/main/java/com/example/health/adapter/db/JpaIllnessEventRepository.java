package com.example.health.adapter.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaIllnessEventRepository extends JpaRepository<IllnessEventEntity, String> {
}
