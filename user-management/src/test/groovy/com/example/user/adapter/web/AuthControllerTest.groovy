package com.example.user.adapter.web

import com.example.health.api.model.SigninRequest
import com.example.health.api.model.SignupRequest
import com.example.health.domain.User
import com.example.user.application.AuthService
import com.example.user.application.TokenService
import tools.jackson.databind.ObjectMapper
import org.spockframework.spring.SpringBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import spock.lang.Specification

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(controllers = [AuthController])
@org.springframework.test.context.ActiveProfiles("test")
@org.springframework.context.annotation.Import(com.example.user.adapter.web.mapper.UserMapperImpl)
class AuthControllerTest extends Specification {

    @Autowired
    MockMvc mvc

    @Autowired
    ObjectMapper objectMapper

    @SpringBean
    AuthService authService = Mock()

    @SpringBean
    TokenService tokenService = Mock()



    def "should signup successfully"() {
        given:
        def request = new SignupRequest(email: "test@example.com", password: "password123", name: "Test User")
        def user = new User("test@example.com", "hashed_password123", "Test User")
        
        authService.signup("test@example.com", "password123", "Test User") >> user
        tokenService.generateToken(user) >> "mocked-jwt-token"


        expect:
        mvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath('$.user.email').value("test@example.com"))
                .andExpect(jsonPath('$.user.name').value("Test User"))
                .andExpect(jsonPath('$.token').exists())
    }

    def "should signin successfully"() {
        given:
        def request = new SigninRequest(email: "test@example.com", password: "password123")
        def user = new User("test@example.com", "hashed_password123", "Test User")

        authService.signin("test@example.com", "password123") >> Optional.of(user)
        tokenService.generateToken(user) >> "mocked-jwt-token"


        expect:
        mvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath('$.user.email').value("test@example.com"))
    }
}
