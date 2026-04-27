package com.readna.common.constants;

import java.time.Duration;

public final class Expiration {
    private Expiration() {
    }

    public static final Duration ACCESS_TOKEN = Duration.ofSeconds(15);
    public static final Duration REFRESH_TOKEN = Duration.ofDays(30);
    public static final Duration PASSWORD_RESET_TOKEN = Duration.ofMinutes(15);
}
