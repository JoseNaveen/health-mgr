package com.example.user.adapter.web;

import com.nimbusds.jose.jwk.JWKSet;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class JwkSetController {

    private final com.example.user.config.RotatingKeysManager keysManager;

    public JwkSetController(com.example.user.config.RotatingKeysManager keysManager) {
        this.keysManager = keysManager;
    }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> keys() {
        return this.keysManager.getJwkSet().toJSONObject();
    }
}
