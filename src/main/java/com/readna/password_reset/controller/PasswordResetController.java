package com.readna.password_reset.controller;

import com.readna.password_reset.dto.CodeRequest;
import com.readna.password_reset.dto.EmailRequest;
import com.readna.password_reset.dto.NewPasswordRequest;
import com.readna.password_reset.service.PasswordResetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/password-reset")
public class PasswordResetController {
    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/request")
    public ResponseEntity<Void> requestPasswordReset(@RequestBody EmailRequest request) {
        return passwordResetService.startPasswordReset(request);
    }

    @PostMapping("/verify")
    public void verifyCode(@CookieValue(name = "PASSWORD_RESET_TOKEN", required = false) String token,
                           @RequestBody CodeRequest request) {
        passwordResetService.checkVerificationCode(request, token);
    }

    @PostMapping("/confirm")
    public ResponseEntity<Void> resetPassword(@CookieValue(name = "PASSWORD_RESET_TOKEN", required = false) String token,
                                              @RequestBody NewPasswordRequest request) {
        return passwordResetService.resetUserPassword(request, token);
    }
}
