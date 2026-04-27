package com.readna.user.controller;

import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.user.model.UserProfile;
import com.readna.user.dto.ProfileUpdateRequest;
import com.readna.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserProfile getMe(@AuthenticationPrincipal AuthUserPrincipal authUser) {
        return userService.getMe(authUser.id());
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMe(@AuthenticationPrincipal AuthUserPrincipal authUser,
                         @ModelAttribute ProfileUpdateRequest request) {
        userService.updateMe(authUser.id(), request);
    }
}
