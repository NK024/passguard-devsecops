package com.devsecops.passguard;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Business logic: gives a password a score from 0 to 6 and tips to improve it.
 * Each check is also counted as a Prometheus metric (passguard_checks_total).
 */
@Service
public class PasswordStrengthService {

    public static final int MAX_LENGTH = 128;

    /** A few of the most used passwords in the world: attackers try these first. */
    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "123456", "123456789", "12345678", "password", "password1", "qwerty",
            "azerty", "111111", "000000", "abc123", "iloveyou", "admin",
            "welcome", "motdepasse", "sunshine", "football","tunisie2024", "bonjour123", "espoir2025");


    private final MeterRegistry meterRegistry;

    public PasswordStrengthService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public PasswordReport evaluate(String password) {
        String value = password == null ? "" : password;
        List<String> tips = new ArrayList<>();
        int score = 0;

        // 1) Length is the most important rule
        if (value.length() >= 12) {
            score += 2;
        } else if (value.length() >= 8) {
            score += 1;
            tips.add("Use at least 12 characters.");
        } else {
            tips.add("Too short: use at least 12 characters.");
        }

        // 2) Variety of characters
        if (value.chars().anyMatch(Character::isLowerCase)) score++; else tips.add("Add lowercase letters.");
        if (value.chars().anyMatch(Character::isUpperCase)) score++; else tips.add("Add uppercase letters.");
        if (value.chars().anyMatch(Character::isDigit)) score++; else tips.add("Add numbers.");
        if (value.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) score++; else tips.add("Add a symbol like ! ? # @.");

        // 3) Bad patterns
        if (value.matches(".*(.)\\1\\1.*")) {
            score = Math.max(0, score - 1);
            tips.add("Avoid repeating the same character 3 times in a row.");
        }
        if (COMMON_PASSWORDS.contains(value.toLowerCase(Locale.ROOT))) {
            score = 0;
            tips.add("This is one of the most common passwords: never use it.");
        }

        Strength strength = Strength.fromScore(score);

        // Custom metric for Grafana: how many weak / medium / strong passwords were checked
        meterRegistry.counter("passguard.checks", "strength", strength.name().toLowerCase(Locale.ROOT))
                .increment();

        return new PasswordReport(score, strength, tips);
    }
}
