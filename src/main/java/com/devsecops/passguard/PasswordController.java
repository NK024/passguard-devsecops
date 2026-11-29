package com.devsecops.passguard;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * REST API.
 * POST is used (not GET) so the password travels in the request body,
 * never in the URL, where it would end up in browser history and server logs.
 */
@RestController
@RequestMapping("/api")
public class PasswordController {

    private final PasswordStrengthService service;

    public PasswordController(PasswordStrengthService service) {
        this.service = service;
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "app", "PassGuard",
                "version", "1.0.0",
                "message", "Password strength checker secured by a DevSecOps pipeline");
    }

    @PostMapping("/password/check")
    public PasswordReport check(@RequestBody PasswordRequest request) {
        if (request == null || request.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
        }
        if (request.password().length() > PasswordStrengthService.MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is too long");
        }
        return service.evaluate(request.password());
    }
}
