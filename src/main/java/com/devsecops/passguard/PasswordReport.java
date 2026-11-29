package com.devsecops.passguard;

import java.util.List;

/** The JSON answer sent back to the client. The password itself is never returned. */
public record PasswordReport(int score, Strength strength, List<String> tips) {
}
