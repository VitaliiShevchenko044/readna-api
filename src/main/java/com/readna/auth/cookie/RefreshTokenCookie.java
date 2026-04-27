package com.readna.auth.cookie;

import com.readna.common.constants.Expiration;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

public class RefreshTokenCookie {
    private static final String REFRESH_COOKIE = "REFRESH_TOKEN";

    public static ResponseCookie save(String token) {
        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict")
                .path("/api/auth/refresh")
                .maxAge(Expiration.REFRESH_TOKEN)
                .build();
    }

    public static ResponseCookie delete() {
        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict")
                .path("/api/auth/logout")
                .maxAge(Duration.ZERO)
                .build();
    }
}
