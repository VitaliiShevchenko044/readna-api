package com.readna.password_reset.cookie;

import com.readna.common.constants.Expiration;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

public class PasswordResetTokenCookie {
    private static final String PASSWORD_RESET_COOKIE = "PASSWORD_RESET_TOKEN";

    public static ResponseCookie save(String token) {
        return ResponseCookie.from(PASSWORD_RESET_COOKIE, token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict")
                .path("/api/auth/password-reset")
                .maxAge(Expiration.PASSWORD_RESET_TOKEN)
                .build();
    }

    public static ResponseCookie delete() {
        return ResponseCookie.from(PASSWORD_RESET_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict")
                .path("/api/auth/password-reset")
                .maxAge(Duration.ZERO)
                .build();
    }
}
