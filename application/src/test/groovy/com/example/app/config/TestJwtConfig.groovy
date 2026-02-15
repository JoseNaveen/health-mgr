package com.example.app.config

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder

import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.time.Instant

@TestConfiguration
class TestJwtConfig {

    private final KeyPair keyPair = generateKeyPair()

    @Bean
    @Primary
    JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withPublicKey(keyPair.public as RSAPublicKey).build()
    }

    @Bean
    JwtTokenGenerator jwtTokenGenerator() {
        return new JwtTokenGenerator(keyPair.private as RSAPrivateKey)
    }

    private KeyPair generateKeyPair() {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA")
        keyPairGenerator.initialize(2048)
        return keyPairGenerator.generateKeyPair()
    }

    // Helper class to sign tokens
    static class JwtTokenGenerator {
        private final RSAPrivateKey privateKey

        JwtTokenGenerator(RSAPrivateKey privateKey) {
            this.privateKey = privateKey
        }

        String createToken(String userId) {
            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key-id").build()
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(userId)
                    .issueTime(java.util.Date.from(Instant.now()))
                    .expirationTime(java.util.Date.from(Instant.now().plusSeconds(3600)))
                    .build()

            SignedJWT signedJWT = new SignedJWT(header, claims)
            signedJWT.sign(new RSASSASigner(privateKey))
            return signedJWT.serialize()
        }
    }
}
