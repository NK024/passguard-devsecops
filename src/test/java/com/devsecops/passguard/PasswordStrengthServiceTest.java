package com.devsecops.passguard;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordStrengthServiceTest {

    private SimpleMeterRegistry registry;
    private PasswordStrengthService service;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        service = new PasswordStrengthService(registry);
    }

    @Test
    void shortPasswordIsWeak() {
        PasswordReport report = service.evaluate("abc");
        assertEquals(Strength.WEAK, report.strength());
        assertTrue(report.tips().contains("Too short: use at least 12 characters."));
    }

    @Test
    void commonPasswordGetsZero() {
        PasswordReport report = service.evaluate("Password1");
        assertEquals(0, report.score());
        assertEquals(Strength.WEAK, report.strength());
    }

    @Test
    void tunisianCommonPasswordGetsZero() {
        PasswordReport report = service.evaluate("Tunisie2024");
        assertEquals(0, report.score());
        assertEquals(Strength.WEAK, report.strength());
    }


    

    @Test
    void mediumPassword() {
        PasswordReport report = service.evaluate("Sunflower22");
        assertEquals(Strength.MEDIUM, report.strength());
    }

    @Test
    void longAndVariedPasswordIsStrong() {
        PasswordReport report = service.evaluate("Tunis#Exam2026!");
        assertEquals(6, report.score());
        assertEquals(Strength.STRONG, report.strength());
        assertTrue(report.tips().isEmpty());
    }

    @Test
    void repeatedCharactersLoseAPoint() {
        PasswordReport report = service.evaluate("Aaaa#Bbbb2026!");
        assertEquals(5, report.score());
    }

    @Test
    void nullIsTreatedAsEmpty() {
        assertEquals(Strength.WEAK, service.evaluate(null).strength());
    }

    @Test
    void eachCheckIsCountedAsAMetric() {
        service.evaluate("abc");
        service.evaluate("Tunis#Exam2026!");
        assertEquals(1.0, registry.counter("passguard.checks", "strength", "weak").count());
        assertEquals(1.0, registry.counter("passguard.checks", "strength", "strong").count());
    }
}
