package com.readna.user.dto;

import org.springframework.web.multipart.MultipartFile;

public record ProfileUpdateRequest(
        String name,
        String surname,
        String bio,
        MultipartFile avatar) {
}
