package com.readna.common.security.handler;

import com.readna.common.exception.ErrorResponseWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final ErrorResponseWriter errorResponseWriter;

    public CustomAuthenticationFailureHandler(ErrorResponseWriter errorResponseWriter) {
        this.errorResponseWriter = errorResponseWriter;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        errorResponseWriter.write(
                response,
                HttpServletResponse.SC_BAD_REQUEST,
                "INVALID_EMAIL_OR_PASSWORD",
                "Невірна електронна адреса або пароль. Перевірте правильність введених даних і спробуйте ще раз"
        );
    }
}
