package com.readna.auth.cache;

import com.readna.common.constants.CacheName;
import com.readna.common.exception.ApiException;
import com.readna.common.security.principal.AuthUserPrincipal;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenCacheService {

    @CachePut(value = CacheName.REFRESH_TOKENS, key = "#token")
    public AuthUserPrincipal put(String token, AuthUserPrincipal authUserPrincipal) {
        return authUserPrincipal;
    }

    @Cacheable(value = CacheName.REFRESH_TOKENS, key = "#token", condition = "#token != null")
    public AuthUserPrincipal get(String token) {
        throw new ApiException(
                HttpStatus.UNAUTHORIZED.value(),
                "REFRESH_TOKEN_EXPIRED_OR_INVALID",
                "Токен оновлення відсутній, недійсний або прострочений");
    }

    @CacheEvict(value = CacheName.REFRESH_TOKENS, key = "#token")
    public void evict(String token) {
    }
}
