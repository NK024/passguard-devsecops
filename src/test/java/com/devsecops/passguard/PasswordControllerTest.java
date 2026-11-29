package com.devsecops.passguard;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordControllerTest {

    private final PasswordController controller =
            new PasswordController(new PasswordStrengthService(new SimpleMeterRegistry()));

    @Test
    void infoReturnsAppName() {
        assertEquals("PassGuard", controller.info().get("app"));
    }

    @Test
    void checkReturnsAReport() {
        PasswordReport report = controller.check(new PasswordRequest("Tunis#Exam2026!"));
        assertEquals(Strength.STRONG, report.strength());
    }

    @Test
    void missingPasswordIsRejected() {
        assertThrows(ResponseStatusException.class, () -> controller.check(new PasswordRequest(null)));
    }

    @Test
    void tooLongPasswordIsRejected() {
        String tooLong = "a".repeat(PasswordStrengthService.MAX_LENGTH + 1);
        assertThrows(ResponseStatusException.class, () -> controller.check(new PasswordRequest(tooLong)));
    }
}
