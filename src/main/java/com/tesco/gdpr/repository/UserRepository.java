package com.tesco.gdpr.repository;

import com.tesco.gdpr.model.User;

import java.util.Collection;
import java.util.Optional;

/**
 * Where users are stored. The service depends only on this interface,
 * so the in-memory version can later be replaced by a database version.
 */
public interface UserRepository {

    void save(User user);

    Optional<User> findById(String userId);

    Collection<User> findAll();

    /** @return true if the user existed and was deleted */
    boolean deleteById(String userId);
}