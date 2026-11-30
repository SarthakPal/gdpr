package com.tesco.gdpr.repository;

import com.tesco.gdpr.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple store: userId -> User.
 * One map gives O(1) save, find, login update and delete.
 * ConcurrentHashMap because logins and the cleanup job can run at the same time.
 */
public final class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersById = new ConcurrentHashMap<>();

    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "user");
        usersById.put(user.getUserId(), user);
    }

    @Override
    public Optional<User> findById(String userId) {
        return Optional.ofNullable(usersById.get(userId));
    }

    @Override
    public Collection<User> findAll() {
        return List.copyOf(usersById.values());   // snapshot: safe to loop over while deleting
    }

    @Override
    public boolean deleteById(String userId) {
        return usersById.remove(userId) != null;
    }
}