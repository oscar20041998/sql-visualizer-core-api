package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegisterRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegistrationResponse;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;

public interface AuthenticationService {

    RegistrationResponse register(RegisterRequest request);

    AuthenticationResponse authenticate(AuthenticationRequest request);

    AuthenticationResponse completeLogin(User user);

    AuthenticationResponse refresh(String rawRefreshToken);

    void signout(String rawRefreshToken);

    String generateToken(User user);

    String generateRefreshToken(User user);
}
