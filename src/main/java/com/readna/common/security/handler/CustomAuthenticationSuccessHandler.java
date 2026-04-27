package com.readna.common.security.handler;

import com.readna.auth.cookie.RefreshTokenCookie;
import com.readna.auth.dto.response.AuthResponse;
import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.common.security.userdetails.CustomUserDetails;
import com.readna.common.security.token.TokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final TokenService tokenService;
    private final ObjectMapper objectMapper;

    public CustomAuthenticationSuccessHandler(TokenService tokenService, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        AuthUserPrincipal authUser =
                new AuthUserPrincipal(userDetails.user().getId(), userDetails.user().getRole());

        String accessToken = tokenService.issueAccessToken(authUser);
        String refreshToken = tokenService.issueRefreshToken(authUser);

        response.addHeader(HttpHeaders.SET_COOKIE, RefreshTokenCookie.save(refreshToken).toString());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        objectMapper.writeValue(
                response.getOutputStream(),
                new AuthResponse(accessToken)
        );
    }
}
