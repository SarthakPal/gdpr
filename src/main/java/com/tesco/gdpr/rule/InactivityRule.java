package com.tesco.gdpr.rule;

import com.tesco.gdpr.model.User;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Delete users who have not logged in for longer than a given period.
 * Period covers every case in the problem: Period.ofDays(30), Period.ofMonths(1), Period.ofYears(2)...
 *
 * Rule: delete if lastLoginDate is BEFORE (today - period).
 * Example, 30 days, today = 24 Nov: cutoff = 25 Oct.
 *   last login 25 Oct -> keep (exactly 30 days)
 *   last login 24 Oct -> delete (31 days)
 */
public final class InactivityRule implements RetentionRule {

    private final Period maxInactivity;

    public InactivityRule(Period maxInactivity) {
        Objects.requireNonNull(maxInactivity, "maxInactivity");
        if (maxInactivity.isNegative() || maxInactivity.isZero()) {
            throw new IllegalArgumentException("maxInactivity must be positive: " + maxInactivity);
        }
        this.maxInactivity = maxInactivity;
    }

    public static InactivityRule ofDays(int days) {
        return new InactivityRule(Period.ofDays(days));
    }

    public static InactivityRule ofMonths(int months) {
        return new InactivityRule(Period.ofMonths(months));
    }

    @Override
    public String getName() {
        return "InactiveFor" + maxInactivity;
    }

    @Override
    public boolean shouldDelete(User user, LocalDate today) {
        LocalDate cutoff = today.minus(maxInactivity);
        return user.getLastLoginDate().isBefore(cutoff);
    }
}