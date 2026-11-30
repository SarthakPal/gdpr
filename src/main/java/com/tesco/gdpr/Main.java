package com.tesco.gdpr;

import com.tesco.gdpr.model.User;
import com.tesco.gdpr.repository.InMemoryUserRepository;
import com.tesco.gdpr.rule.InactivityRule;
import com.tesco.gdpr.service.GdprComplianceService;
import com.tesco.gdpr.util.DateParser;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Demo: delete users inactive for more than 30 days, as if today were 24 Nov 2026.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // Fixed clock so the demo always gives the same output. In production: Clock.systemUTC()
        /*Clock clock = Clock.fixed(
                LocalDate.of(2026, 11, 24).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneId.of("UTC"));*/

        Clock clock = Clock.systemUTC();

        GdprComplianceService service = new GdprComplianceService(
                new InMemoryUserRepository(),
                List.of(InactivityRule.ofDays(30)),
                clock);

        service.registerUser(new User("u1", "a@x.com", DateParser.parseIso("2026-11-20")));          // 4 days ago
        service.registerUser(new User("u2", "b@x.com", DateParser.parseDayMonthYear("25/10/2026"))); // exactly 30 days
        service.registerUser(new User("u3", "c@x.com", DateParser.parseDayMonthYear("24/10/2026"))); // 31 days
        service.registerUser(new User("u4", "d@x.com", DateParser.parseIso("2026-01-15")));          // ~10 months

        System.out.println("Would delete: " + service.findUsersToDelete());
        System.out.println("Deleted:      " + service.deleteInactiveUsers());
        System.out.println("Would delete now: " + service.findUsersToDelete());
    }
}