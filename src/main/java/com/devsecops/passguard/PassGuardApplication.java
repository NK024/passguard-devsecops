package com.devsecops.passguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of PassGuard: a small API that checks how strong a password is.
 */
@SpringBootApplication
public class PassGuardApplication {

    private static final String GITHUB_TOKEN = "ghp_1234567890abcdef1234567890abcdef1234";

    public static void main(String[] args) {
        SpringApplication.run(PassGuardApplication.class, args);
    }
}
