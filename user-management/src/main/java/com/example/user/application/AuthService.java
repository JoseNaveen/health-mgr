package com.example.user.application;

import com.example.health.domain.User;
import com.example.health.port.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User signup(String email, String password, String name) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User already exists");
        }
        // In a real app, hash the password here!
        // String hashedPassword = passwordEncoder.encode(password);
        String hashedPassword = "hashed_" + password;

        User newUser = new User(email, hashedPassword, name);
        return userRepository.save(newUser);
    }

    public Optional<User> signin(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Verify password
            // if (passwordEncoder.matches(password, user.getPasswordHash()))
            if (user.getPasswordHash().equals("hashed_" + password)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public void logout() {
        // Stateless JWT usually doesn't need server-side logout unless blacklisting
    }
}
