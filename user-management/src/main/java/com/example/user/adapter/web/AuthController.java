package com.example.user.adapter.web;

import com.example.health.api.AuthApi;
import com.example.health.api.model.AuthResponse;
import com.example.health.api.model.SigninRequest;
import com.example.health.api.model.SignupRequest;
import com.example.health.api.model.UserDto;
import com.example.health.domain.User;
import com.example.user.application.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Optional;
import java.util.UUID;

@RestController
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final com.example.user.adapter.web.mapper.UserMapper userMapper;
    private final com.example.user.application.TokenService tokenService;

    public AuthController(AuthService authService,
            com.example.user.adapter.web.mapper.UserMapper userMapper,
            com.example.user.application.TokenService tokenService) {
        this.authService = authService;
        this.userMapper = userMapper;
        this.tokenService = tokenService;
    }

    @Override
    public ResponseEntity<AuthResponse> signup(SignupRequest request) {
        try {
            User user = authService.signup(request.getEmail(), request.getPassword(), request.getName());
            return ResponseEntity.ok(createAuthResponse(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Override
    public ResponseEntity<AuthResponse> signin(SigninRequest request) {
        Optional<User> user = authService.signin(request.getEmail(), request.getPassword());
        return user.map(u -> ResponseEntity.ok(createAuthResponse(u)))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @Override
    public ResponseEntity<Void> logout() {
        authService.logout();
        return ResponseEntity.ok().build();
    }

    private AuthResponse createAuthResponse(User user) {
        AuthResponse response = userMapper.toAuthResponse(user);
        response.setToken(tokenService.generateToken(user));
        return response;
    }
}
