package com.example.app.adapter.web

import com.example.app.adapter.web.mapper.IllnessEventMapper
import com.example.app.config.SecurityConfig
import com.example.health.api.model.DailyEventSummary as ApiDailyEventSummary
import com.example.health.domain.DailyEventSummary as DomainDailyEventSummary
import com.example.health.domain.IllnessType
import com.example.health.service.IllnessService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import spock.lang.Specification
import spock.mock.DetachedMockFactory

import java.time.LocalDate
import java.time.LocalDateTime

import com.example.app.config.TestJwtConfig
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(controllers = [CalendarSummaryController])
@org.springframework.test.context.ActiveProfiles("test")
@Import([Mocks.class, SecurityConfig.class, TestJwtConfig.class])
class CalendarSummaryControllerTest extends Specification {

    @Autowired
    MockMvc mvc

    @Autowired
    IllnessService illnessService

    @Autowired
    IllnessEventMapper mapper

    @Autowired
    TestJwtConfig.JwtTokenGenerator tokenGenerator

    @TestConfiguration
    static class Mocks {
        def factory = new DetachedMockFactory()

        @Bean
        IllnessService illnessService() {
            return factory.Mock(IllnessService)
        }

        @Bean
        IllnessEventMapper illnessEventMapper() {
            return factory.Mock(IllnessEventMapper)
        }
    }

    def "should return daily summary"() {
        given: "A user ID and a date"
        def userId = "test-user"
        def date = LocalDate.of(2023, 10, 27)
        
        and: "A domain summary returned by the service"
        def domainSummary = new DomainDailyEventSummary(
                "evt-123",
                IllnessType.MIGRAINE,
                8,
                LocalDateTime.of(2023, 10, 27, 10, 0),
                LocalDateTime.of(2023, 10, 27, 12, 0)
        )
        illnessService.getDailySummary(userId, date) >> [domainSummary]

        and: "The mapper converts it to DTO"
        mapper.toDailyEventSummaryDto(domainSummary) >> new ApiDailyEventSummary(
                eventId: "evt-123",
                eventType: ApiDailyEventSummary.EventTypeEnum.MIGRAINE, // Assuming enum mapping
                severity: 8
        )

        when: "The endpoint is called with the date"
        def token = tokenGenerator.createToken(userId)
        def result = mvc.perform(get("/calendar/summary")
                .param("date", "2023-10-27")
                .header("Authorization", "Bearer " + token))

        then: "It returns 200 OK with the summary list"
        result.andExpect(status().isOk())
                .andExpect(jsonPath('$[0].eventId').value("evt-123"))
                .andExpect(jsonPath('$[0].severity').value(8))
    }

    def "should return daily summary range"() {
        given: "A user ID and a date range"
        def userId = "test-user"
        def startDate = LocalDate.of(2023, 10, 27)
        def endDate = LocalDate.of(2023, 10, 28)

        and: "A list of domain summaries returned by the service"
        def domainSummary1 = new DomainDailyEventSummary(
                "evt-1", IllnessType.MIGRAINE, 8,
                LocalDateTime.of(2023, 10, 27, 10, 0), LocalDateTime.of(2023, 10, 27, 12, 0))
        def domainSummary2 = new DomainDailyEventSummary(
                "evt-2", IllnessType.FIBROMYALGIA, 5,
                LocalDateTime.of(2023, 10, 28, 10, 0), LocalDateTime.of(2023, 10, 28, 12, 0))

        illnessService.getDailySummaryRange(userId, startDate, endDate) >> [domainSummary1, domainSummary2]

        and: "The mapper converts them to DTOs"
        mapper.toDailyEventSummaryDto(domainSummary1) >> new ApiDailyEventSummary(
                eventId: "evt-1", eventType: ApiDailyEventSummary.EventTypeEnum.MIGRAINE, severity: 8)
        mapper.toDailyEventSummaryDto(domainSummary2) >> new ApiDailyEventSummary(
                eventId: "evt-2", eventType: ApiDailyEventSummary.EventTypeEnum.FIBROMYALGIA, severity: 5)

        when: "The range endpoint is called"
        def token = tokenGenerator.createToken(userId)
        def result = mvc.perform(get("/calendar/summary/range")
                .param("startDate", "2023-10-27")
                .param("endDate", "2023-10-28")
                .header("Authorization", "Bearer " + token))

        then: "It returns 200 OK with the summary list"
        result.andExpect(status().isOk())
                .andExpect(jsonPath('$[0].eventId').value("evt-1"))
                .andExpect(jsonPath('$[1].eventId').value("evt-2"))
    }
}
