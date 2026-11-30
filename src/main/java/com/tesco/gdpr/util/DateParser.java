package com.tesco.gdpr.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Turns date text from input files / APIs into LocalDate.
 *
 *   ISO text "2026-11-24"  -> LocalDate.parse(text)                      (no formatter needed)
 *   Other    "24/11/2026"  -> LocalDate.parse(text, DateTimeFormatter.ofPattern("dd/MM/uuuu"))
 */
public final class DateParser {

    /** dd = day, MM = month (capital M; small m means minutes!), uuuu = year. */
    public static final DateTimeFormatter DD_MM_YYYY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    /** Parses ISO format: yyyy-MM-dd, e.g. "2026-11-24". */
    public static LocalDate parseIso(String text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    /** Parses dd/MM/yyyy, e.g. "24/11/2026". */
    public static LocalDate parseDayMonthYear(String text) {
        return parse(text, DD_MM_YYYY);
    }

    private static LocalDate parse(String text, DateTimeFormatter formatter) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Date text must not be blank");
        }
        try {
            return LocalDate.parse(text.trim(), formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date '" + text + "', expected format " + formatter, e);
        }
    }
}