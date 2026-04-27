package com.readna.user.service;

import com.readna.common.constants.CacheName;
import com.readna.common.constants.Paths;
import com.readna.common.exception.ApiException;
import com.readna.common.util.ImageHandler;
import com.readna.user.model.UserProfile;
import com.readna.user.dto.ProfileUpdateRequest;
import com.readna.user.entity.User;
import com.readna.user.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class UserService {
    private final UserRepository userRepository;
    public static final String USER_NOT_FOUND_MESSAGE = "Користувача не знайдено";

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Cacheable(value = CacheName.USERS, key = "#id")
    public UserProfile getMe(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND.value(),
                "USER_NOT_FOUND",
                USER_NOT_FOUND_MESSAGE
        ));
        return new UserProfile(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getBio(),
                user.getAvatarUrl(),
                user.getRole()
        );
    }

    @CacheEvict(value = CacheName.USERS, key = "#id")
    public void updateMe(Long id, ProfileUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND.value(),
                "USER_NOT_FOUND",
                USER_NOT_FOUND_MESSAGE));

        user.setName(request.name());
        user.setSurname(request.surname());
        user.setBio(request.bio());

        if (request.avatar() != null) {
            String avatarPath = ImageHandler.saveImageAsWebp(request.avatar(), Paths.STORAGE_USERS_AVATARS);
            try {
                Path AVATAR_DIR = Path.of(Paths.STORAGE_USERS_AVATARS);
                String fileName = user.getAvatarUrl();
                Files.deleteIfExists(AVATAR_DIR.resolve(fileName));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            user.setAvatarUrl(avatarPath);
        }

        userRepository.save(user);
    }
}
