package com.app.sqlvisualizer_core_api.domain.user.service;

import lombok.Getter;

@Getter
public class OAuthAuthenticationException extends RuntimeException {

    private final int status;
    private final String code;

    public OAuthAuthenticationException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
