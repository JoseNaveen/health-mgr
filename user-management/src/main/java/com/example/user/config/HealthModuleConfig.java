package com.example.user.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@ComponentScan(basePackages = { "com.example.health" })
@Profile("!test")
public class HealthModuleConfig {
}
