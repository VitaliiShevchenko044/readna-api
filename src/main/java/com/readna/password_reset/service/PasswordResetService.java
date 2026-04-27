package com.readna.password_reset.service;

import com.readna.common.constants.Expiration;
import com.readna.common.exception.ApiException;
import com.readna.common.security.provider.AuthProvider;
import com.readna.common.util.EmailSender;
import com.readna.password_reset.cache.PasswordResetTokenCacheService;
import com.readna.password_reset.cookie.PasswordResetTokenCookie;
import com.readna.password_reset.dto.CodeRequest;
import com.readna.password_reset.dto.EmailRequest;
import com.readna.password_reset.dto.NewPasswordRequest;
import com.readna.password_reset.exception.CodeMismatchException;
import com.readna.password_reset.cache.PasswordResetCache;
import com.readna.user.entity.User;
import com.readna.user.repository.UserRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {
    private final UserRepository userRepository;
    private final PasswordResetTokenCacheService passwordResetTokenCacheService;
    private final EmailSender emailSender;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetTokenCacheService passwordResetTokenCacheService,
                                EmailSender emailSender,
                                PasswordEncoder passwordEncoder) {
        this.passwordResetTokenCacheService = passwordResetTokenCacheService;
        this.userRepository = userRepository;
        this.emailSender = emailSender;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<Void> startPasswordReset(EmailRequest request) {
        String email = request.email();
        Optional<Long> optUserId = userRepository.getIdByEmail(email);
        if (optUserId.isEmpty()) throw new ApiException(
                HttpStatus.FORBIDDEN.value(),
                "EMAIL_NOT_FOUND",
                "Електронна адреса не зареєстрована в системі. Перевірте правильність введених даних");

        int code = 100_000 + new SecureRandom().nextInt(900_000);
        String token = UUID.randomUUID().toString();

        passwordResetTokenCacheService.put(token, new PasswordResetCache(optUserId.get(), code, false, 3));

        emailSender.sendCode(email, "Код для зміни пароля", "Ваш код: " + code + ". " +
                "Він дійсний " + Expiration.PASSWORD_RESET_TOKEN.toMinutes() + " хвилин");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, PasswordResetTokenCookie.save(token).toString())
                .build();
    }

    public void checkVerificationCode(CodeRequest request, String token) {

        int requestCode = request.code();

        PasswordResetCache passwordResetCache = passwordResetTokenCacheService.get(token);

        int attempts = passwordResetCache.attempts();
        int redisCode = passwordResetCache.code();

        if (redisCode != requestCode) {
            passwordResetTokenCacheService.put(token, new PasswordResetCache(passwordResetCache.userId(), redisCode, false, attempts - 1));
            if (attempts - 1 <= 0) {
                passwordResetTokenCacheService.evict(token);
                throw new ApiException(
                        HttpStatus.FORBIDDEN.value(),
                        "ATTEMPTS_EXCEEDED",
                        "Ви використали всі доступні спроби. Натисніть кнопку «Створити новий запит», щоб почати спочатку");

            } else {
                throw new CodeMismatchException(attempts - 1);
            }
        } else {
            passwordResetTokenCacheService.put(token, new PasswordResetCache(passwordResetCache.userId(), redisCode, true, 3));
        }
    }

    public ResponseEntity<Void> resetUserPassword(NewPasswordRequest request, String token) {
        PasswordResetCache passwordResetCache = passwordResetTokenCacheService.get(token);

        if (passwordResetCache.verified()) {
            Optional<User> optUser = userRepository.findById(passwordResetCache.userId());
            if (optUser.isPresent()) {
                User user = optUser.get();
                user.setProvider(AuthProvider.LOCAL);
                user.setPassword(passwordEncoder.encode(request.password()));
                userRepository.save(user);
            }
            passwordResetTokenCacheService.evict(token);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, PasswordResetTokenCookie.delete().toString())
                .build();
    }
}
