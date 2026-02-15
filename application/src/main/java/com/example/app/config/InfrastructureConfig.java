package com.example.app.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.example.health.service.IllnessService;

@Configuration
@ComponentScan(basePackages = "com.example.health")
@EnableJpaRepositories(basePackages = "com.example.health.adapter.db")
@EntityScan(basePackages = "com.example.health.adapter.db")
public class InfrastructureConfig {

    // Restoring the bean definition here
    @Bean
    public IllnessService illnessService(com.example.health.port.IllnessEventRepository repository,
            com.example.health.port.CalendarRepository calendarRepository) {
        return new IllnessService(repository, calendarRepository);
    }
}
