package com.example.health.adapter.db

import com.example.health.adapter.db.JpaDailyCalendarRepository
import com.example.health.adapter.db.JpaIllnessEventRepository
import com.example.health.adapter.db.TestConfig
import com.example.health.domain.IllnessEvent
import com.example.health.domain.IllnessType
import com.example.health.service.IllnessService
import com.example.health.port.CalendarRepository
import com.example.health.port.IllnessEventRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.spock.Testcontainers
import org.testcontainers.utility.DockerImageName
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDateTime
import groovy.util.logging.Slf4j

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestConfig)
@Slf4j
class IllnessServiceIntegrationSpec extends Specification {

    @Shared
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"))

    @Autowired
    IllnessEventRepository illnessEventRepository

    @Autowired
    CalendarRepository calendarRepository

    // Injecting JPA repositories for direct verification
    @Autowired
    JpaIllnessEventRepository jpaIllnessEventRepository

    @Autowired
    JpaDailyCalendarRepository jpaDailyCalendarRepository

    IllnessService illnessService

    @DynamicPropertySource
    static void registerPgProperties(DynamicPropertyRegistry registry) {
        if (!postgres.isRunning()) {
            try {
                postgres.start()
            } catch (Exception e) {
                System.err.println "FAILED TO START POSTGRES IN ILLNESS SPEC: " + e.getMessage()
                e.printStackTrace()
                throw e
            }
        }
        System.out.println "POSTGRES STARTED. JDBC URL: " + postgres.getJdbcUrl()
        registry.add("spring.datasource.url", postgres::getJdbcUrl)
        registry.add("spring.datasource.username", postgres::getUsername)
        registry.add("spring.datasource.password", postgres::getPassword)
    }

    def setup() {
        illnessService = new IllnessService(illnessEventRepository, calendarRepository)
    }

    def "should save illness event and sync to calendar"() {
        given: "an illness event"
        log.info("Starting test: should test the save illness event and sync to calendar")
        def now = LocalDateTime.now()
        def event = new IllnessEvent("evt-1", IllnessType.MIGRAINE, now)
        event.userId = "user-1"
        event.endTime = now.plusHours(1)
        event.notes = "Integration Test Note"
        event.eventPublishTime = now

        when: "logging the event"
        illnessService.logEvent(event)

        then: "it is saved in the postgres database via illness repository"
        def savedEvent = jpaIllnessEventRepository.findById("evt-1").orElse(null)
        savedEvent != null
        savedEvent.notes == "Integration Test Note"
        savedEvent.startTime != null
        savedEvent.eventPublishTime != null

        and: "it is synced to the calendar in postgres"
        def calendarEntryId = "user-1:" + now.toLocalDate().toString()
        def calendarEntry = jpaDailyCalendarRepository.findById(calendarEntryId).orElse(null)
        calendarEntry != null
        calendarEntry.eventsJson.contains("evt-1")
        log.info("Calendar entry ${calendarEntry}")
    }
}
