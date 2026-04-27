package com.readna.auth.controller;

import com.readna.auth.dto.response.AuthResponse;
import com.readna.auth.dto.request.RegisterRequest;
import com.readna.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> logout(
            @CookieValue(name = "REFRESH_TOKEN") String token) {
        return authService.logout(token);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> rotateTokens(
            @CookieValue(name = "REFRESH_TOKEN", required = false) String token) {
        return authService.rotateTokens(token);
    }
}