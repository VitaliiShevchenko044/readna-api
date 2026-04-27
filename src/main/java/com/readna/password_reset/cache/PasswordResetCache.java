package com.readna.password_reset.cache;

public record PasswordResetCache(
        long userId,
        int code,
        boolean verified,
        int attempts) {
}
