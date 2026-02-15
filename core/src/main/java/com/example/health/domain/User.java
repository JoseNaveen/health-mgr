package com.example.health.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private String id;
    private String email;
    private String passwordHash;
    private String name;
    private List<String> roles;

    public User(String email, String passwordHash, String name) {
        this.id = UUID.randomUUID().toString();
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.roles = new ArrayList<>();
        this.roles.add("USER"); // Default role
    }

    // Constructor for persistence
    public User(String id, String email, String passwordHash, String name, List<String> roles) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.roles = new ArrayList<>(roles);
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public List<String> getRoles() {
        return new ArrayList<>(roles);
    }

    public void addRole(String role) {
        this.roles.add(role);
    }
}
