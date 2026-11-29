package com.devsecops.passguard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Checks that the whole Spring application starts without errors. */
@SpringBootTest
class PassGuardApplicationTest {

    @Test
    void contextLoads() {
        // If the application context fails to start, this test fails.
    }
}
