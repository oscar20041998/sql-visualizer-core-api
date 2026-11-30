package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationErrorResponse;
import com.app.sqlvisualizer_core_api.domain.user.service.InvalidRefreshTokenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthenticationExceptionHandler {

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<AuthenticationErrorResponse> handleInvalidRefreshToken() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthenticationErrorResponse(
                        "REFRESH_TOKEN_INVALID",
                        "Refresh token is invalid, expired, or revoked."
                ));
    }
}
