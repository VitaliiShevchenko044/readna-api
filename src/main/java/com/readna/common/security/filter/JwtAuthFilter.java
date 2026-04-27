package com.readna.common.security.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.readna.common.exception.ErrorResponseWriter;
import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.common.security.permission.Permission;
import com.readna.common.security.role.Role;
import com.readna.common.security.token.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final TokenService tokenService;
    private final ErrorResponseWriter errorResponseWriter;

    public JwtAuthFilter(TokenService tokenService, ErrorResponseWriter errorResponseWriter) {
        this.tokenService = tokenService;
        this.errorResponseWriter = errorResponseWriter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);

            try {
                DecodedJWT decodedJWT = tokenService.validateAccessToken(accessToken);

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    String roleName = decodedJWT.getClaim("role").asString();
                    Role role = Role.valueOf(roleName);
                    long id = Long.parseLong(decodedJWT.getSubject());

                    AuthUserPrincipal authUser = new AuthUserPrincipal(id, role);

                    List<GrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority(role.name()));
                    for (Permission permission : role.getPermissions()) {
                        authorities.add(new SimpleGrantedAuthority(permission.name()));
                    }

                    UsernamePasswordAuthenticationToken authToken =
                            UsernamePasswordAuthenticationToken.authenticated(authUser, null, authorities);
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (JWTVerificationException e) {
                errorResponseWriter.write(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "ACCESS_TOKEN_INVALID",
                        "Токен доступу недійсний або прострочений"
                );
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
