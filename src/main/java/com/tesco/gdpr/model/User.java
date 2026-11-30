package com.tesco.gdpr.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A registered user and the date they last logged in.
 */
public final class User {

    private final String userId;
    private final String email;
    private final LocalDate lastLoginDate;

    public User(String userId, String email, LocalDate lastLoginDate) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        this.userId = userId.trim();
        this.email = email.trim();
        this.lastLoginDate = Objects.requireNonNull(lastLoginDate, "lastLoginDate");
    }

    /** Returns a copy with a new login date. User stays immutable. */
    public User withLastLoginDate(LocalDate newLoginDate) {
        return new User(userId, email, newLoginDate);
    }

    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getLastLoginDate() {
        return lastLoginDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User)) {
            return false;
        }
        return userId.equals(((User) o).userId);
    }

    @Override
    public int hashCode() {
        return userId.hashCode();
    }

    @Override
    public String toString() {
        // Email deliberately not printed: personal data should not leak into logs (GDPR)
        return "User{id='" + userId + "', lastLogin=" + lastLoginDate + "}";
    }
}