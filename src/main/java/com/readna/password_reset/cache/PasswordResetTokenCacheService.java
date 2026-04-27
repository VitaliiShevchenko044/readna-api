package com.readna.password_reset.cache;

import com.readna.common.constants.CacheName;
import com.readna.common.exception.ApiException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetTokenCacheService {

    @CachePut(value = CacheName.PASSWORD_RESET_TOKENS, key = "#token")
    public PasswordResetCache put(String token, PasswordResetCache passwordResetCache) {
        return passwordResetCache;
    }

    @Cacheable(value = CacheName.PASSWORD_RESET_TOKENS, key = "#token", condition = "#token != null ")
    public PasswordResetCache get(String token) {
        throw new ApiException(HttpStatus.FORBIDDEN.value(),
                "CODE_NOT_FOUND",
                "Термін дії коду для відновлення пароля закінчився.\n" +
                        "Натисніть кнопку «Створити новий запит», щоб почати спочатку");
    }

    @CacheEvict(value = CacheName.PASSWORD_RESET_TOKENS, key = "#token")
    public void evict(String token) {
    }
}
