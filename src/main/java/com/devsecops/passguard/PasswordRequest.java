package com.devsecops.passguard;

/** The JSON body the client sends: {"password": "..."} */
public record PasswordRequest(String password) {
}
