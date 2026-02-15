package com.example.app.adapter.web

import com.example.health.api.model.CreateIllnessEventRequest
import com.example.health.api.model.IllnessEventResponse
import com.example.health.domain.IllnessEvent
import com.example.health.domain.IllnessType
import com.example.health.service.IllnessService
import com.example.app.adapter.web.mapper.IllnessEventMapper
import com.example.app.config.SecurityConfig
import tools.jackson.databind.ObjectMapper
import org.spockframework.spring.SpringBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import spock.lang.Specification
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import spock.mock.DetachedMockFactory

import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

import com.example.app.config.TestJwtConfig
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath

@WebMvcTest(controllers = [IllnessEventController])
@org.springframework.test.context.ActiveProfiles("test")
@org.springframework.context.annotation.Import([Mocks.class, SecurityConfig.class, TestJwtConfig.class])
class IllnessEventControllerTest extends Specification {

    @Autowired
    MockMvc mvc

    // Mock dependencies required by App.java's illnessService bean
    @SpringBean
    com.example.health.port.IllnessEventRepository illnessEventRepository = Mock()

    @SpringBean
    com.example.health.port.CalendarRepository calendarRepository = Mock()

    @Autowired
    IllnessService illnessService
    
    @Autowired
    IllnessEventMapper mapper

    @TestConfiguration
    static class Mocks {
        def factory = new DetachedMockFactory()

        @Bean
        IllnessEventMapper illnessEventMapper() {
            return factory.Mock(IllnessEventMapper)
        }
        
        @Bean
        IllnessService illnessService() {
            return factory.Mock(IllnessService)
        }
    }

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    TestJwtConfig.JwtTokenGenerator tokenGenerator

    def "should create event"() {
        given: "A valid illness event request and a user ID"
        def request = new CreateIllnessEventRequest(
                type: CreateIllnessEventRequest.TypeEnum.MIGRAINE,
                startTime: OffsetDateTime.now(),
                painSeverity: 8
        )
        def userId = "test-user-id"
        def token = tokenGenerator.createToken(userId)

        when: "The create endpoint is invoked with a valid JWT token"
        // Simulate an authenticated request with a JWT containing the user ID
        def result = mvc.perform(post("/events")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

        then: "The event is processed with the user ID and a Created status is returned"
        // Verify the mapper is called to convert the DTO
        1 * mapper.toDomain(_) >> { CreateIllnessEventRequest req ->
             def e = new IllnessEvent(IllnessType.MIGRAINE, OffsetDateTime.now().toLocalDateTime())
             e.setSeverity(8)
             return e
        }
        // Verify the service logs the event and crucially, that the userId was propagated
        1 * illnessService.logEvent(_ as IllnessEvent) >> { IllnessEvent ie ->
            assert ie.type == IllnessType.MIGRAINE
            assert ie.severity == 8
            assert ie.userId == userId
        }
        1 * mapper.toResponse(_) >> new IllnessEventResponse()
        result.andExpect(status().isCreated())
    }

    def "should return history"() {
        given: "An existing illness event in the system"
        def event = new IllnessEvent(IllnessType.FIBROMYALGIA, LocalDateTime.now())
        event.setSeverity(5)
        // Stub the service to return the event
        illnessService.getAllEvents() >> [event] 

        when: "The events endpoint is requested by an authenticated user"
        def token = tokenGenerator.createToken("user-id")
        def result = mvc.perform(get("/events")
                .header("Authorization", "Bearer " + token))

        then: "The list of events is returned with correct data"
        // Stub the mapper to return a DTO
        1 * mapper.toResponse(_) >> { IllnessEvent e ->
            return new IllnessEventResponse(type: "FIBROMYALGIA", painSeverity: 5)
        }
        result.andExpect(status().isOk())
                .andExpect(jsonPath('$[0].type').value("FIBROMYALGIA"))
                .andExpect(jsonPath('$[0].painSeverity').value(5))
    }
    
    def "should validate request"() {
        given: "An invalid illness event request (missing required fields, invalid values)"
        def request = new CreateIllnessEventRequest(
            // Missing type and startTime
            painSeverity: 11 // Invalid max (assuming max is 10)
        )
        
        when: "The create endpoint is invoked"
        def token = tokenGenerator.createToken("user-id")
        def result = mvc.perform(post("/events")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                
        then: "A Bad Request status is returned due to validation errors"
        result.andExpect(status().isBadRequest())
    }
}
