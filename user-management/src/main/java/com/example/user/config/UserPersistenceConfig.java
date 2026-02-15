package com.example.user.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EntityScan(basePackages = { "com.example.health" })
@EnableJpaRepositories(basePackages = { "com.example.health" })
@org.springframework.context.annotation.Profile("!test")
public class UserPersistenceConfig {
}
