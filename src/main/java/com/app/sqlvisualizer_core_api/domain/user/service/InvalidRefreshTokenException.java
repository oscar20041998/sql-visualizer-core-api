package com.app.sqlvisualizer_core_api.domain.user.service;

public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException() {
        super("Refresh token is invalid, expired, or revoked.");
    }
}
