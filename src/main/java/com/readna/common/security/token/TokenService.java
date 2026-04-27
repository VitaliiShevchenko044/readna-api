package com.readna.common.security.token;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.readna.auth.cache.RefreshTokenCacheService;
import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.common.constants.Expiration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
public class TokenService {
    private final Algorithm ALGORITHM;
    private final RefreshTokenCacheService refreshTokenCacheService;

    public TokenService(@Value("${jwt.secret}") String SECRET_KEY,
                        RefreshTokenCacheService refreshTokenCacheService) {
        this.ALGORITHM = Algorithm.HMAC256(SECRET_KEY);
        this.refreshTokenCacheService = refreshTokenCacheService;
    }

    public String issueAccessToken(AuthUserPrincipal authUser) {
        return JWT.create()
                .withSubject(String.valueOf(authUser.id()))
                .withClaim("role", authUser.role().name())
                .withExpiresAt(new Date(System.currentTimeMillis() + Expiration.ACCESS_TOKEN.toMillis()))
                .sign(ALGORITHM);
    }

    public DecodedJWT validateAccessToken(String token) {
        JWTVerifier verifier = JWT.require(ALGORITHM).build();
        return verifier.verify(token);
    }

    public String issueRefreshToken(AuthUserPrincipal authUser) {
        String refreshToken = UUID.randomUUID().toString();
        refreshTokenCacheService.put(refreshToken, authUser);
        return refreshToken;
    }

    public AuthToken rotateTokens(String refreshToken) {
        AuthUserPrincipal authUser = refreshTokenCacheService.get(refreshToken);
        refreshTokenCacheService.evict(refreshToken);

        String newAccessToken = issueAccessToken(authUser);
        String newRefreshToken = issueRefreshToken(authUser);

        return new AuthToken(newAccessToken, newRefreshToken);
    }

    public void revokeRefreshToken(String refreshToken) {
        refreshTokenCacheService.evict(refreshToken);
    }
}
