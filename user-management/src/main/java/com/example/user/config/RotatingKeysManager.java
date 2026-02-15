package com.example.user.config;

import com.nimbusds.jose.KeySourceException;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class RotatingKeysManager implements JWKSource<SecurityContext> {

    private final List<JWK> keys = new CopyOnWriteArrayList<>();

    public RotatingKeysManager() {
        rotateKey(); // generate initial key
    }

    @Scheduled(cron = "0 0 0 * * ?") // Rotate daily at midnight
    public void rotateKey() {
        JWK newKey = generateKey();
        keys.add(0, newKey); // Add to front

        // Keep only last 5 keys
        if (keys.size() > 5) {
            keys.remove(keys.size() - 1);
        }
    }

    private JWK generateKey() {
        KeyPair keyPair = KeyUtils.generateRsaKey();
        return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .keyID(UUID.randomUUID().toString())
                .build();
    }

    public List<JWK> getAllKeys() {
        return new ArrayList<>(keys);
    }

    public JWKSet getJwkSet() {
        return new JWKSet(getAllKeys());
    }

    @Override
    public List<JWK> get(JWKSelector jwkSelector, SecurityContext context) throws KeySourceException {
        return jwkSelector.select(new JWKSet(keys));
    }
}
