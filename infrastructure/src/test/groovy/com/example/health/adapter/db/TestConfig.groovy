package com.example.health.adapter.db

import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.ComponentScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.boot.autoconfigure.domain.EntityScan

@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackages = "com.example.health.adapter.db")
@EntityScan(basePackages = "com.example.health.adapter.db")
@ComponentScan(basePackages = "com.example.health.adapter.db")
class TestConfig {
}
