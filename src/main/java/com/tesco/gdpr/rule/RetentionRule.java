package com.tesco.gdpr.rule;

import com.tesco.gdpr.model.User;

import java.time.LocalDate;

/**
 * Decides whether a user's data must be deleted (Strategy pattern).
 * New rules (e.g. "account closed", "never verified email") = new class, no other change.
 */
public interface RetentionRule {

    String getName();

    /**
     * @param user  the user to check
     * @param today the current date (passed in, never read from the system clock here, so it is testable)
     * @return true if this user must be deleted
     */
    boolean shouldDelete(User user, LocalDate today);
}