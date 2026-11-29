package com.devsecops.passguard;

/** The three levels a password can get. */
public enum Strength {
    WEAK, MEDIUM, STRONG;

    public static Strength fromScore(int score) {
        if (score >= 5) {
            return STRONG;
        }
        if (score >= 3) {
            return MEDIUM;
        }
        return WEAK;
    }
}
