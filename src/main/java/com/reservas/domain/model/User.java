package com.reservas.domain.model;

import java.time.Instant;
import java.util.UUID;

public class User {

    private UUID id;
    private String email;
    private String password;
    private String fullName;
    private UserRole role;
    private Instant createdAt;
    private Instant updatedAt;

    public User() {}

    public User(UUID id, String email, String password, String fullName, UserRole role) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public static User createCustomer(String email, String password, String fullName) {
        return new User(UUID.randomUUID(), email, password, fullName, UserRole.CUSTOMER);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}
