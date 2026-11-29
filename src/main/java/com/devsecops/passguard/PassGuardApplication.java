package com.devsecops.passguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of PassGuard: a small API that checks how strong a password is.
 */
@SpringBootApplication
public class PassGuardApplication {

    public static void main(String[] args) {
        SpringApplication.run(PassGuardApplication.class, args);
    }
}
