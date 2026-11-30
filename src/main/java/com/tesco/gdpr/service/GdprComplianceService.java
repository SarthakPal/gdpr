package com.tesco.gdpr.service;

import com.tesco.gdpr.model.User;
import com.tesco.gdpr.repository.UserRepository;
import com.tesco.gdpr.rule.RetentionRule;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Records logins and deletes users that any retention rule says must go.
 * Clock is injected so tests can pretend "today" is any date.
 */
public final class GdprComplianceService {

    private final UserRepository repository;
    private final List<RetentionRule> rules;
    private final Clock clock;

    public GdprComplianceService(UserRepository repository, List<RetentionRule> rules, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException("At least one retention rule is required");
        }
        for (RetentionRule rule : rules) {
            Objects.requireNonNull(rule, "rules must not contain null");
        }
        this.rules = List.copyOf(rules);
    }

    public void registerUser(User user) {
        repository.save(user);
    }

    /** Called on every successful login: moves lastLoginDate to today. */
    public void recordLogin(String userId) {
        User user = repository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown user: " + userId));
        repository.save(user.withLastLoginDate(today()));
    }

    /** Users that WOULD be deleted today. Useful for a dry run / audit report before deleting. */
    public List<String> findUsersToDelete() {
        LocalDate today = today();
        List<String> toDelete = new ArrayList<>();
        for (User user : repository.findAll()) {
            if (matchesAnyRule(user, today)) {
                toDelete.add(user.getUserId());
            }
        }
        return List.copyOf(toDelete);
    }

    /**
     * Deletes every user that matches at least one rule.
     * @return ids of the users actually deleted (for the GDPR audit log)
     */
    public List<String> deleteInactiveUsers() {
        List<String> deleted = new ArrayList<>();
        for (String userId : findUsersToDelete()) {
            if (repository.deleteById(userId)) {
                deleted.add(userId);
            }
        }
        return List.copyOf(deleted);
    }

    private boolean matchesAnyRule(User user, LocalDate today) {
        for (RetentionRule rule : rules) {
            if (rule.shouldDelete(user, today)) {
                return true;
            }
        }
        return false;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}