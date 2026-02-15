package com.example.health.adapter.db

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.spock.Testcontainers
import spock.lang.Specification
import spock.lang.Shared

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@org.springframework.context.annotation.Import(TestConfig)
class PostgresIntegrationSpec extends Specification {

    @Shared
    static PostgreSQLContainer postgres = new PostgreSQLContainer(org.testcontainers.utility.DockerImageName.parse("postgres:16-alpine"))

    @Autowired
    JpaDailyCalendarRepository repository

    @DynamicPropertySource
    static void registerPgProperties(DynamicPropertyRegistry registry) {
        if (!postgres.isRunning()) {
            postgres.start()
        }
        registry.add("spring.datasource.url", postgres::getJdbcUrl)
        registry.add("spring.datasource.username", postgres::getUsername)
        registry.add("spring.datasource.password", postgres::getPassword)
    }

    def "should save and retrieve daily calendar events as JSONB"() {
        given: "a daily calendar entity with JSON content"
        def id = "user-123:2024-01-01"
        def json = '[{"eventId":"evt-1", "type":"MIGRAINE", "severity":8}]'
        def entity = new DailyCalendarEntity(id, json)

        when: "the entity is saved"
        repository.save(entity)

        then: "it can be retrieved from Postgres"
        def saved = repository.findById(id).orElse(null)
        saved != null
        saved.eventsJson == json
    }
}
