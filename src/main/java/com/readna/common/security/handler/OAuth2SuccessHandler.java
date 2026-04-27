package com.readna.common.security.handler;

import com.readna.auth.cookie.RefreshTokenCookie;
import com.readna.common.constants.Paths;
import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.common.security.provider.AuthProvider;
import com.readna.common.security.role.Role;
import com.readna.common.security.token.TokenService;
import com.readna.common.util.ImageHandler;
import com.readna.user.entity.User;
import com.readna.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final UserRepository userRepository;
    private final TokenService tokenService;

    public OAuth2SuccessHandler(UserRepository userRepository, TokenService tokenService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        assert oAuth2User != null;
        String name = oAuth2User.getAttribute("given_name");
        String surname = oAuth2User.getAttribute("family_name");
        String email = oAuth2User.getAttribute("email");
        String avatarUrl = oAuth2User.getAttribute("picture");

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();

                    newUser.setName(name);
                    newUser.setSurname(surname);
                    newUser.setEmail(email);
                    newUser.setProvider(AuthProvider.GOOGLE);
                    newUser.setRole(Role.USER);

                    String avatarName = ImageHandler.saveImageFromUrl(avatarUrl, Paths.STORAGE_USERS_AVATARS);
                    newUser.setAvatarUrl(avatarName);

                    return userRepository.save(newUser);
                });


        AuthUserPrincipal authUser = new AuthUserPrincipal(user.getId(), user.getRole());
        String refreshToken = tokenService.issueRefreshToken(authUser);

        response.addHeader(HttpHeaders.SET_COOKIE, RefreshTokenCookie.save(refreshToken).toString());

        response.sendRedirect("http://localhost:5173");
    }
}
