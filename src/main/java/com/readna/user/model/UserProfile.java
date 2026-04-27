package com.readna.user.model;

import com.readna.common.security.role.Role;

public record UserProfile(
        Long id,
        String name,
        String surname,
        String bio,
        String avatarUrl,
        Role role) {
}
