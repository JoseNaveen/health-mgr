package com.example.user.application

import com.example.health.domain.User
import com.example.user.config.RotatingKeysManager
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.ActiveProfiles
import spock.lang.Specification

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import com.example.user.config.JwtConfig
import spock.lang.Specification

@SpringBootTest(classes = [TokenService, JwtConfig, RotatingKeysManager])
@ActiveProfiles("test")
class TokenServiceIntegrationTest extends Specification {

    @Autowired
    TokenService tokenService

    @Autowired
    JwtDecoder jwtDecoder

    @Autowired
    RotatingKeysManager rotatingKeysManager

    def "should generate valid JWT token with correct claims"() {
        given:
        def user = new User("test@example.com", "hashed_pwd", "Test User")
        user.roles = ["ROLE_USER", "ROLE_ADMIN"]

        when:
        String tokenValue = tokenService.generateToken(user)

        then:
        tokenValue != null
        !tokenValue.isEmpty()

        when:
        println "Token Value: $tokenValue"
        def jwt = jwtDecoder.decode(tokenValue)

        then:
        jwt != null
        jwt.subject == "test@example.com"
        jwt.claims.get("userId") == user.id
        jwt.claims.get("scope") == "ROLE_USER ROLE_ADMIN" || jwt.claims.get("scope") == "ROLE_ADMIN ROLE_USER"
        jwt.expiresAt != null
        jwt.issuedAt != null
    }

    def "rotating keys manager should provide keys for validation"() {
        expect:
        !rotatingKeysManager.allKeys.isEmpty()
    }
}
