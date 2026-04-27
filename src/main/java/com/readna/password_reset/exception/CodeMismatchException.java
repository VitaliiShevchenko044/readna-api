package com.readna.password_reset.exception;

import com.readna.common.exception.ApiException;
import org.springframework.http.HttpStatus;

public class CodeMismatchException extends ApiException {

    public CodeMismatchException(int attempt) {
        super(
                HttpStatus.FORBIDDEN.value(),
                "INVALID_CODE",
                "Введений код не збігається з надісланим. " + pluralize(attempt)
        );
    }

    private static String pluralize(int attempt) {
        if (attempt == 1) return "У Вас залишилася ще 1 спроба.";
        return "У Вас залишилося ще " + attempt + " спроби.";
    }
}
