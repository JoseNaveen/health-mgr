package com.example.app;

import com.example.health.domain.IllnessEvent;
import com.example.health.domain.IllnessType;
import com.example.health.service.IllnessService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.time.LocalDateTime;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    // @Bean
    // public IllnessService
    // illnessService(com.example.health.port.IllnessEventRepository repository,
    // com.example.health.port.CalendarRepository calendarRepository) {
    // return new IllnessService(repository, calendarRepository);
    // }
}
