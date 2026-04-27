package com.readna.auth.service;

import com.readna.auth.dto.response.AuthResponse;
import com.readna.auth.cookie.RefreshTokenCookie;
import com.readna.auth.dto.request.RegisterRequest;
import com.readna.common.exception.ApiException;
import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.common.security.provider.AuthProvider;
import com.readna.common.security.role.Role;
import com.readna.common.security.token.AuthToken;
import com.readna.common.security.token.TokenService;
import com.readna.user.entity.User;
import com.readna.user.repository.UserRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       TokenService tokenService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<AuthResponse> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(
                    HttpStatus.CONFLICT.value(),
                    "EMAIL_ALREADY_EXISTS",
                    "Обліковий запис з такою електронною адресою вже існує."
            );
        }

        User user = new User();
        user.setName(request.name());
        user.setSurname(request.surname());
        user.setEmail(request.email());
        user.setProvider(AuthProvider.LOCAL);
        user.setRole(Role.USER);
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        AuthUserPrincipal authUser = new AuthUserPrincipal(savedUser.getId(), savedUser.getRole());

        String accessToken = tokenService.issueAccessToken(authUser);
        String refreshToken = tokenService.issueRefreshToken(authUser);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, RefreshTokenCookie.save(refreshToken).toString())
                .body(new AuthResponse(accessToken));
    }

    public ResponseEntity<AuthResponse> rotateTokens(String token) {
        AuthToken tokens = tokenService.rotateTokens(token);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, RefreshTokenCookie.save(tokens.refreshToken()).toString())
                .body(new AuthResponse(tokens.accessToken()));
    }

    public ResponseEntity<Void> logout(String token) {
        tokenService.revokeRefreshToken(token);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, RefreshTokenCookie.delete().toString())
                .build();
    }
}
