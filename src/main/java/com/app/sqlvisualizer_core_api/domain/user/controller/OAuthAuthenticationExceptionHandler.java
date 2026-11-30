package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthErrorResponse;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthAuthenticationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OAuthAuthenticationExceptionHandler {

    @ExceptionHandler(OAuthAuthenticationException.class)
    public ResponseEntity<OAuthErrorResponse> handleOAuthAuthenticationException(
            OAuthAuthenticationException exception
    ) {
        return ResponseEntity.status(exception.getStatus())
                .body(new OAuthErrorResponse(exception.getCode(), exception.getMessage()));
    }
}
